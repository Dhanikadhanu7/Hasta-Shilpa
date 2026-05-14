package com.example.hastashilpa.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class CostCalculatorViewModel : ViewModel() {

    private val _result = MutableLiveData<Calculation?>()
    val result: LiveData<Calculation?> = _result
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun calculate(
        materialCost: Double,
        laborHours: Double,
        hourlyWage: Double,
        profitMarginPercent: Double,
    ) {
        if (
            materialCost < 0.0 ||
            laborHours < 0.0 ||
            hourlyWage < 0.0 ||
            profitMarginPercent < 0.0
        ) {
            _error.value = "Values cannot be negative."
            _result.value = null
            return
        }
        if (profitMarginPercent > 500.0) {
            _error.value = "Profit margin is too high. Keep it below 500%."
            _result.value = null
            return
        }
        _error.value = null
        val laborCost = laborHours * hourlyWage
        val profit = materialCost * (profitMarginPercent / 100.0)
        val final = materialCost + laborCost + profit
        _result.value = Calculation(
            materialCost = materialCost,
            laborHours = laborHours,
            hourlyWage = hourlyWage,
            laborCost = laborCost,
            profitMarginPercent = profitMarginPercent,
            finalPrice = final,
            suggestedProfit = profit
        )
    }

    fun consumeError() {
        _error.value = null
    }

    data class Calculation(
        val materialCost: Double,
        val laborHours: Double,
        val hourlyWage: Double,
        val laborCost: Double,
        val profitMarginPercent: Double,
        val finalPrice: Double,
        val suggestedProfit: Double,
    )
}
