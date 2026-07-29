package com.example.f1widgetapp.data.api

import android.util.Log
import com.example.f1widgetapp.data.LocalDataSource
import com.example.f1widgetapp.data.modals.Constructor
import com.example.f1widgetapp.data.modals.ConstructorStandingUpdate
import com.example.f1widgetapp.data.modals.Driver
import com.example.f1widgetapp.data.modals.DriverStandingUpdate
import com.example.f1widgetapp.data.modals.Race

class Api(
    private val api: F1InfoApi,
    private val localDriversData: LocalDataSource
) : ApiInterface {

    override suspend fun getDrivers(): Result<List<Driver>> {
        return try {
            val drivers = api.getDrivers().mrData.driverTable?.drivers
                ?.filter { it.driverNumber != null }
                ?: return Result.success(emptyList())
            val localData = localDriversData.drivers.getAdditionalInfo()

            val result = drivers.map { driver ->
                val additionalInfo = localData[driver.driverId]
                if (additionalInfo != null) {
                    driver.copy(
                        teamName = additionalInfo.teamName ?: driver.teamName,
                        teamColor = additionalInfo.teamColor ?: driver.teamColor,
                    )
                } else {
                    driver
                }
            }
            Result.success(result)
        } catch (e: Exception) {
            Log.e("Api", "Error fetching drivers", e)
            Result.failure(e)
        }
    }

    override suspend fun getDriversStandings(): Result<List<DriverStandingUpdate>> {
        return try {
            val response = api.getDriverStandings()
            val standingsList = response.mrData.standingsTable?.standingsLists?.firstOrNull()
                ?: return Result.success(emptyList())

            val result = (standingsList.driverStandings ?: emptyList()).map { standing ->
                DriverStandingUpdate(
                    driverId = standing.driver.driverId,
                    position = standing.position ?: "DNF",
                    points =  standing.points ?: "0"
                )
            }
            Result.success(result)
        } catch (e: Exception) {
            Log.e("F1Api", "Error fetching driver standings", e)
            Result.failure(e)
        }
    }

    override suspend fun getConstructors(): Result<List<Constructor>> {
        return try {
            val constructors = api.getConstructors().mrData.constructorTable?.constructors ?: return Result.success(emptyList())
            val localData = localDriversData.constructors.getAdditionalInfo()

            val result = constructors.map { ref ->
                val additionalInfo = localData[ref.constructorId]
                Constructor(
                    constructorId = ref.constructorId,
                    name = ref.name,
                    nationality = ref.nationality,
                    url = ref.url,
                    teamColor = additionalInfo?.teamColor
                )
            }
            Result.success(result)
        } catch (e: Exception) {
            Log.e("Api", "Error fetching constructors", e)
            Result.failure(e)
        }
    }

    override suspend fun getConstructorsStandings(): Result<List<ConstructorStandingUpdate>> {
        return try {
            val response = api.getConstructorStandings()
            val standingsList = response.mrData.standingsTable?.standingsLists?.firstOrNull()
                ?: return Result.success(emptyList())

            val result = (standingsList.constructorStandings ?: emptyList()).map { standing ->
                ConstructorStandingUpdate(
                    constructorId = standing.constructor.constructorId,
                    position = standing.position ?: "DNF",
                    points = standing.points ?: "0",
                    wins = standing.wins ?: "0"
                )
            }
            Result.success(result)
        } catch (e: Exception) {
            Log.e("Api", "Error fetching constructor standings", e)
            Result.failure(e)
        }
    }

    override suspend fun getRaceSchedule(): Result<List<Race>> {
        return try {
            val response = api.getRaceSchedule()
            val result = response.mrData.raceTable.races.map { raceResponse ->
                Race(
                    round = raceResponse.round,
                    season = raceResponse.season,
                    raceName = raceResponse.raceName,
                    date = raceResponse.date,
                    time = raceResponse.time,
                    circuitName = raceResponse.circuit?.circuitName,
                    sprintDate = raceResponse.sprint?.date,
                    sprintTime = raceResponse.sprint?.time
                )
            }
            Result.success(result)
        } catch (e: Exception) {
            Log.e("Api", "Error fetching race schedule", e)
            Result.failure(e)
        }
    }
}
