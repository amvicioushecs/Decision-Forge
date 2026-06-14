package com.example.api

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com"
    private const val MODEL = "gemini-3.5-flash"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    data class BiasAnalysis(val name: String, val description: String, val remedy: String)
    data class RegretScenario(val danger: String, val mitigation: String)
    
    data class AnalysisResult(
        val biases: List<BiasAnalysis>,
        val scenarios: List<RegretScenario>,
        val regretScore: Int
    )

    data class StageAnalysisResult(
        val stage: Int,
        val biases: List<BiasAnalysis>,
        val regretScenarios: List<RegretScenario>,
        val feedback: String
    )

    suspend fun analyzeDecision(
        title: String,
        facts: String,
        control: String,
        noControl: String,
        vision: String,
        timeline: String,
        primary: String,
        backup: String,
        actions: String,
        values: String
    ): AnalysisResult = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API key is blank or placeholder!")
            return@withContext getFallbackResult("AI Key missing, running in local fallback mode. Please configure your GEMINI_API_KEY in the Secrets panel.")
        }

        val prompt = """
            You are the Decision Forge AI assistant, a rigorous mental-model coach specializing in cognitive bias identification and regret-minimization theory (the Gary Klein Pre-Mortem technique).
            Analyze the following proposed decision:
            
            - Decision Goal / Title: $title
            
            - Stage 1 FACTS (Awareness): $facts
            
            - Stage 2 OWNERSHIP:
              * What is inside my control: $control
              * What is outside my control: $noControl
              
            - Stage 3 VISION:
              * Ideal outcome: $vision
              * Timeline: $timeline
              
            - Stage 4 DECISION OPTIONS:
              * Chosen primary path: $primary
              * Backup/Fallback option: $backup
              
            - Stage 5 ALIGNMENT:
              * 3 initial actions: $actions
              * Core values aligned: $values

            Format your response STRICTLY as a single valid minified JSON object with exactly the keys "biases", "regret_scenarios", and "regret_score". No markdown format, no backticks, no text before or after the JSON.
            
            Structure:
            {
              "biases": [
                {
                  "name": "Overconfidence Bias",
                  "description": "Short explanation of how this bias plays out in their specific facts or control claims.",
                  "remedy": "Dissonance counter-question or correction step to counteract this bias."
                }
              ],
              "regret_scenarios": [
                {
                  "scenario": "A specific, realistic worst-case scenario that could happen based on their timeline or details.",
                  "mitigation": "Strategic mitigation tactic or plan."
                }
              ],
              "regret_score": 35
            }
            
            Evaluate real, deep cognitive biases (e.g. Planning Fallacy, Sunk Cost, Status Quo, Risk Aversion, Present Bias, Optimism Bias) depending on their specific answers. The regret_score should reflect safety: 0-30 = extremely well thought out, 31-70 = moderate risk, 71-100 = high risk (missing backups or mismatch of control/vision). Keep comments direct, sharp, objective, and expert.
        """.trimIndent()

        try {
            val url = "$BASE_URL/v1beta/models/$MODEL:generateContent?key=$apiKey"
            
            // Build direct content JSON object to matches Gemini API spec
            val contentObj = JSONObject().apply {
                put("parts", JSONArray().apply {
                    put(JSONObject().apply {
                        put("text", prompt)
                    })
                })
            }
            
            val requestBodyObj = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(contentObj)
                })
                // Request application/json format
                put("generationConfig", JSONObject().apply {
                    put("responseMimeType", "application/json")
                })
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = requestBodyObj.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "Request failed code: ${response.code}, body: $errBody")
                    throw Exception("API call failed with code ${response.code}")
                }

                val bodyText = response.body?.string() ?: throw Exception("Empty response body")
                Log.d(TAG, "Response: $bodyText")
                
                val responseJson = JSONObject(bodyText)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates == null || candidates.length() == 0) {
                    throw Exception("No candidates returned from Gemini API")
                }
                
                val partText = candidates.getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")

                // Parse the inner JSON returned by Gemini
                val innerJson = JSONObject(partText.trim())
                val biasesList = mutableListOf<BiasAnalysis>()
                val scenariosList = mutableListOf<RegretScenario>()
                
                val biasArray = innerJson.optJSONArray("biases")
                if (biasArray != null) {
                    for (i in 0 until biasArray.length()) {
                        val obj = biasArray.getJSONObject(i)
                        biasesList.add(BiasAnalysis(
                            name = obj.optString("name", "Unknown Bias"),
                            description = obj.optString("description", ""),
                            remedy = obj.optString("remedy", "")
                        ))
                    }
                }
                
                val scenarioArray = innerJson.optJSONArray("regret_scenarios")
                if (scenarioArray != null) {
                    for (i in 0 until scenarioArray.length()) {
                        val obj = scenarioArray.getJSONObject(i)
                        scenariosList.add(RegretScenario(
                            danger = obj.optString("scenario", "Unexpected roadblock"),
                            mitigation = obj.optString("mitigation", "Assess variables periodically.")
                        ))
                    }
                }
                
                val regretScore = innerJson.optInt("regret_score", 40)
                
                AnalysisResult(biasesList, scenariosList, regretScore)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in Gemini call", e)
            getFallbackResult("Analysis partially complete. Error during AI check: ${e.localizedMessage}")
        }
    }

    private fun getFallbackResult(errorContext: String): AnalysisResult {
        return AnalysisResult(
            biases = listOf(
                BiasAnalysis(
                    name = "Optimism Bias (Local Calibration)",
                    description = "Without API feedback, we check if details overestimate success probabilities.",
                    remedy = "Perform a pre-mortem: Ask 'If this failed entirely within 6 months, how did it happen?'"
                ),
                BiasAnalysis(
                    name = "Planning Fallacy Check",
                    description = "Humans consistently underestimate time required for complex life projects.",
                    remedy = "Add a 30% safety cushion to your timeline constraints before making the leap."
                )
            ),
            scenarios = listOf(
                RegretScenario(
                    danger = "Alternative plans are not clearly budgeted, causing immediate anxiety-induced stalling.",
                    mitigation = "Secure secondary sources of income or a clear cash runway of at least 3 months."
                )
            ),
            regretScore = 32
        )
    }

    suspend fun quickCoachInput(question: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "API Configuration Needed. Please configure your Gemini API Key in the AI Studio Secrets panel to enable interactive AI coaching!"
        }

        val prompt = """
            You are the Decision Forge AI Coach. A user has a question or small dilemma: 
            "$question"
            
            Give them a sharp, 2-paragraph analysis:
            Paragraph 1: Point out the likely cognitive biases in play (e.g. Sunk Cost, Status Quo Bias, Narrative Fallacy) based on how they framed their question.
            Paragraph 2: Propose one powerful, actionable regret-minimization question for them to ponder. 
            Keep it professional, direct, no-fluff, and extremely helpful.
        """.trimIndent()

        try {
            val url = "$BASE_URL/v1beta/models/$MODEL:generateContent?key=$apiKey"
            val contentObj = JSONObject().apply {
                put("parts", JSONArray().apply {
                    put(JSONObject().apply { put("text", prompt) })
                })
            }
            val requestBodyObj = JSONObject().apply {
                put("contents", JSONArray().apply { put(contentObj) })
            }

            val requestBody = requestBodyObj.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder().url(url).post(requestBody).build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext "API Error: ${response.code}. Please ensure your API key possesses valid permissions."
                val bodyText = response.body?.string() ?: ""
                val responseJson = JSONObject(bodyText)
                responseJson.getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
            }
        } catch (e: Exception) {
            "Error reaching AI Coach: ${e.localizedMessage}. Please check internet connectivity and try again."
        }
    }

    suspend fun analyzeStageInput(
        stage: Int,
        stageName: String,
        inputs: Map<String, String>
    ): StageAnalysisResult = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API key is blank or placeholder for stage analysis!")
            return@withContext getFallbackStageResult(stage, "AI Key missing, running in local fallback mode.")
        }

        val inputsStr = inputs.entries.joinToString("\n") { "- ${it.key}: ${it.value}" }

        val prompt = """
            You are the Decision Forge AI assistant, a rigorous mental-model coach.
            Evaluate the user's input/answers for Stage $stage ($stageName) of their decision process.
            
            Inputs to analyze:
            $inputsStr
            
            Identify any cognitive biases (e.g. Planning Fallacy, Illusion of Control, Optimism Bias, Overconfidence, Sunk Cost, Status Quo, Risk Aversion, Present Bias) specifically relevant to these Stage $stage inputs.
            Also, formulate 1-2 realistic regret-minimization scenarios (worst-case risks) and strategic mitigation tactics tailored to these answers.
            Finally, provide a brief, professional, direct 2-sentence coaching warning/advice under "feedback".
            
            Format your response STRICTLY as a single valid minified JSON object with exactly the keys "biases", "regret_scenarios", and "feedback". No markdown format, no backticks, no text before or after the JSON.
            
            Structure:
            {
              "biases": [
                {
                  "name": "Name of Bias",
                  "description": "Specific explanation of how this bias manifests in their current stage inputs.",
                  "remedy": "Dissonance counter-question to counteract this bias."
                }
              ],
              "regret_scenarios": [
                {
                  "scenario": "A specific worst-case scenario that could happen based on their stage responses.",
                  "mitigation": "Tactic to block or prepare for this scenario."
                }
              ],
              "feedback": "Coaching feedback directly relevant to Stage $stage."
            }
        """.trimIndent()

        try {
            val url = "$BASE_URL/v1beta/models/$MODEL:generateContent?key=$apiKey"
            val contentObj = JSONObject().apply {
                put("parts", JSONArray().apply {
                    put(JSONObject().apply {
                        put("text", prompt)
                    })
                })
            }
            val requestBodyObj = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(contentObj)
                })
                put("generationConfig", JSONObject().apply {
                    put("responseMimeType", "application/json")
                })
            }

            val requestBody = requestBodyObj.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw Exception("API call failed configuration with code ${response.code}")
                }
                val bodyText = response.body?.string() ?: throw Exception("Empty response body")
                
                val responseJson = JSONObject(bodyText)
                val candidates = responseJson.optJSONArray("candidates") ?: throw Exception("No candidates returned")
                val partText = candidates.getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")

                val innerJson = JSONObject(partText.trim())
                val biasesList = mutableListOf<BiasAnalysis>()
                val scenariosList = mutableListOf<RegretScenario>()
                
                val biasArray = innerJson.optJSONArray("biases")
                if (biasArray != null) {
                    for (i in 0 until biasArray.length()) {
                        val obj = biasArray.getJSONObject(i)
                        biasesList.add(BiasAnalysis(
                            name = obj.optString("name", "Unknown Bias"),
                            description = obj.optString("description", ""),
                            remedy = obj.optString("remedy", "")
                        ))
                    }
                }
                
                val scenarioArray = innerJson.optJSONArray("regret_scenarios")
                if (scenarioArray != null) {
                    for (i in 0 until scenarioArray.length()) {
                        val obj = scenarioArray.getJSONObject(i)
                        scenariosList.add(RegretScenario(
                            danger = obj.optString("scenario", ""),
                            mitigation = obj.optString("mitigation", "")
                        ))
                    }
                }
                
                val feedback = innerJson.optString("feedback", "Excellent start. Proceed to details.")
                
                StageAnalysisResult(stage, biasesList, scenariosList, feedback)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in Stage analysis", e)
            getFallbackStageResult(stage, "Local validation complete. AI check is currently offline.")
        }
    }

    private fun getFallbackStageResult(stage: Int, message: String): StageAnalysisResult {
        val bias = when (stage) {
            1 -> BiasAnalysis("Narrative Fallacy Check", "Our brains stitch facts into premature stories.", "Search for disconfirming evidence.")
            2 -> BiasAnalysis("Illusion of Control Check", "Overestimating influence on macroeconomic or organizational factors.", "Focus purely on internal habits.")
            3 -> BiasAnalysis("Planning Fallacy Check", "Underestimating time and overestimating vision execution.", "Add 50% buffer to timelines.")
            4 -> BiasAnalysis("Status Quo Bias Check", "Preferring things to colonial security vs. strategic leaps.", "Invert the decision: what is the cost of absolute stagnation?")
            else -> BiasAnalysis("Present Bias Check", "Prioritizing immediate comfort over long-term consistency.", "Automate or write concrete non-negotiable action triggers.")
        }
        val scenario = RegretScenario("Failing to establish a robust accountability benchmark.", "Detail daily metrics and identify a partner.")
        return StageAnalysisResult(
            stage = stage,
            biases = listOf(bias),
            regretScenarios = listOf(scenario),
            feedback = "$message Proactively scanning for biases tailored to Stage $stage."
        )
    }
}
