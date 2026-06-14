package com.example.data

import kotlinx.coroutines.flow.Flow

class DecisionRepository(private val decisionDao: DecisionDao) {
    val allDecisions: Flow<List<Decision>> = decisionDao.getAllDecisionsFlow()

    suspend fun getDecisionById(id: Long): Decision? {
        return decisionDao.getDecisionById(id)
    }

    suspend fun insert(decision: Decision): Long {
        return decisionDao.insertDecision(decision)
    }

    suspend fun update(decision: Decision) {
        decisionDao.updateDecision(decision)
    }

    suspend fun delete(decision: Decision) {
        decisionDao.deleteDecision(decision)
    }
}
