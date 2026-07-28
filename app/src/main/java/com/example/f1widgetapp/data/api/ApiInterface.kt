package com.example.f1widgetapp.data.api

import com.example.f1widgetapp.data.modals.Constructor
import com.example.f1widgetapp.data.modals.ConstructorStandingUpdate
import com.example.f1widgetapp.data.modals.Driver
import com.example.f1widgetapp.data.modals.DriverStandingUpdate
import com.example.f1widgetapp.data.modals.Race

interface ApiInterface {
    suspend fun getDrivers(): Result<List<Driver>>

    suspend fun getDriversStandings(): Result<List<DriverStandingUpdate>>

    suspend fun getConstructors(): Result<List<Constructor>>

    suspend fun getConstructorsStandings(): Result<List<ConstructorStandingUpdate>>

    suspend fun getRaceSchedule(): Result<List<Race>>
}