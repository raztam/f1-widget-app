package com.example.f1widgetapp.data.repository

import android.content.Context
import android.util.Log
import com.example.f1widgetapp.data.api.ApiInterface
import com.example.f1widgetapp.data.modals.Constructor
import com.example.f1widgetapp.data.modals.ConstructorStandingsWidgetSettings
import com.example.f1widgetapp.data.modals.ConstructorWidgetSettings
import com.example.f1widgetapp.data.modals.Driver
import com.example.f1widgetapp.data.modals.DriverStandingsWidgetSettings
import com.example.f1widgetapp.data.modals.Race
import com.example.f1widgetapp.data.modals.WidgetSettings
import com.example.f1widgetapp.data.room.ConstructorDao
import com.example.f1widgetapp.data.room.DriverDao
import com.example.f1widgetapp.data.room.RaceDao
import com.google.gson.Gson
import java.util.Calendar

class Repository(
    private val driverDao: DriverDao,
    private val raceDao: RaceDao,
    private val constructorDao: ConstructorDao,
    private val remoteDataSource: ApiInterface,
    private val context: Context
) : RepositoryInterface {
    override suspend fun getAllDrivers(): Result<List<Driver>> {
        val localDrivers = driverDao.getAllDrivers()
        return if (localDrivers.isNotEmpty()) {
            Result.success(localDrivers)
        } else {
            upsertDrivers()
        }
    }

    override suspend fun upsertDrivers(): Result<List<Driver>> {
        return remoteDataSource.getDrivers().onSuccess { remoteDrivers ->
            driverDao.upsertDrivers(remoteDrivers)
            updateDriverStandings()
        }
    }

    override suspend fun updateDriverStandings(): Result<Unit> {
        return remoteDataSource.getDriversStandings().onSuccess { standings ->
            Log.d("Repository", "Updating driver standings: $standings")
            standings.forEach { update ->
                driverDao.updateDriverStandings(
                    driverId = update.driverId,
                    position = update.position,
                    points = update.points
                )
            }
        }.map { Unit }
    }

    override suspend fun getDriverByNumber(number: String): Driver? {
        return driverDao.getDriverByNumber(number)
    }

    override suspend fun getAllConstructors(): Result<List<Constructor>> {
        val localConstructors = constructorDao.getAllConstructors()
        return if (localConstructors.isNotEmpty()) {
            Result.success(localConstructors)
        } else {
            upsertConstructors()
        }
    }

    override suspend fun upsertConstructors(): Result<List<Constructor>> {
        return remoteDataSource.getConstructors().onSuccess { remoteConstructors ->
            constructorDao.upsertConstructors(remoteConstructors)
            updateConstructorStandings()
        }
    }

    override suspend fun updateConstructorStandings(): Result<Unit> {
        return remoteDataSource.getConstructorsStandings().onSuccess { standings ->
            Log.d("Repository", "Updating constructor standings: $standings")
            standings.forEach { update ->
                constructorDao.updateConstructorStandings(
                    constructorId = update.constructorId,
                    position = update.position,
                    points = update.points,
                    wins = update.wins
                )
            }
        }.map { Unit }
    }

    override suspend fun getConstructorById(id: String): Constructor? {
        return constructorDao.getConstructorById(id)
    }

    override fun saveWidgetSettings(settings: WidgetSettings, widgetId: Int) {
        val gson = Gson()
        val json = gson.toJson(settings)
        val sharedPreferences = context.getSharedPreferences("widget_drivers", Context.MODE_PRIVATE)
        val key = "widget_settings_$widgetId"

        sharedPreferences
            .edit()
            .putString(key, json)
            .commit()
    }

    override suspend fun getWidgetSettings(widgetId: Int): WidgetSettings {
        val sharedPreferences = context.getSharedPreferences("widget_drivers", Context.MODE_PRIVATE)
        val key = "widget_settings_$widgetId"
        val json = sharedPreferences.getString(key, null)

        return if (json != null) {
            try {
                val gson = Gson()
                gson.fromJson(json, WidgetSettings::class.java)
            } catch (e: Exception) {
                Log.e("Repository", "Error parsing WidgetSettings for widget $widgetId", e)
                WidgetSettings()
            }
        } else {
            WidgetSettings()
        }
    }

    override fun saveConstructorWidgetSettings(settings: ConstructorWidgetSettings, widgetId: Int) {
        val gson = Gson()
        val json = gson.toJson(settings)
        val sharedPreferences = context.getSharedPreferences("widget_constructors", Context.MODE_PRIVATE)
        val key = "widget_settings_$widgetId"

        sharedPreferences
            .edit()
            .putString(key, json)
            .commit()
    }

    override suspend fun getConstructorWidgetSettings(widgetId: Int): ConstructorWidgetSettings {
        val sharedPreferences = context.getSharedPreferences("widget_constructors", Context.MODE_PRIVATE)
        val key = "widget_settings_$widgetId"
        val json = sharedPreferences.getString(key, null)

        return if (json != null) {
            try {
                val gson = Gson()
                gson.fromJson(json, ConstructorWidgetSettings::class.java)
            } catch (e: Exception) {
                Log.e("Repository", "Error parsing ConstructorWidgetSettings for widget $widgetId", e)
                ConstructorWidgetSettings()
            }
        } else {
            ConstructorWidgetSettings()
        }
    }

    override fun saveDriverStandingsWidgetSettings(settings: DriverStandingsWidgetSettings, widgetId: Int) {
        val normalized = settings.copy(displayCount = settings.normalizedDisplayCount)
        val gson = Gson()
        val json = gson.toJson(normalized)
        val sharedPreferences = context.getSharedPreferences("widget_driver_standings", Context.MODE_PRIVATE)
        val key = "widget_settings_$widgetId"

        sharedPreferences
            .edit()
            .putString(key, json)
            .commit()
    }

    override suspend fun getDriverStandingsWidgetSettings(widgetId: Int): DriverStandingsWidgetSettings {
        val sharedPreferences = context.getSharedPreferences("widget_driver_standings", Context.MODE_PRIVATE)
        val key = "widget_settings_$widgetId"
        val json = sharedPreferences.getString(key, null)

        return if (json != null) {
            try {
                val gson = Gson()
                val settings = gson.fromJson(json, DriverStandingsWidgetSettings::class.java)
                settings.copy(displayCount = settings.normalizedDisplayCount)
            } catch (e: Exception) {
                Log.e("Repository", "Error parsing DriverStandingsWidgetSettings for widget $widgetId", e)
                DriverStandingsWidgetSettings()
            }
        } else {
            DriverStandingsWidgetSettings()
        }
    }

    override fun saveConstructorStandingsWidgetSettings(
        settings: ConstructorStandingsWidgetSettings,
        widgetId: Int
    ) {
        val normalized = settings.copy(displayCount = settings.normalizedDisplayCount)
        val gson = Gson()
        val json = gson.toJson(normalized)
        val sharedPreferences =
            context.getSharedPreferences("widget_constructor_standings", Context.MODE_PRIVATE)
        val key = "widget_settings_$widgetId"

        sharedPreferences
            .edit()
            .putString(key, json)
            .commit()
    }

    override suspend fun getConstructorStandingsWidgetSettings(
        widgetId: Int
    ): ConstructorStandingsWidgetSettings {
        val sharedPreferences =
            context.getSharedPreferences("widget_constructor_standings", Context.MODE_PRIVATE)
        val key = "widget_settings_$widgetId"
        val json = sharedPreferences.getString(key, null)

        return if (json != null) {
            try {
                val gson = Gson()
                val settings = gson.fromJson(json, ConstructorStandingsWidgetSettings::class.java)
                settings.copy(displayCount = settings.normalizedDisplayCount)
            } catch (e: Exception) {
                Log.e(
                    "Repository",
                    "Error parsing ConstructorStandingsWidgetSettings for widget $widgetId",
                    e
                )
                ConstructorStandingsWidgetSettings()
            }
        } else {
            ConstructorStandingsWidgetSettings()
        }
    }

    override suspend fun fetchAndSaveRaceSchedule(): Result<Unit> {
        return remoteDataSource.getRaceSchedule().onSuccess { races ->
            raceDao.upsertRaces(races)
            // Clean up old seasons
            val currentYear = Calendar.getInstance().get(Calendar.YEAR).toString()
            raceDao.deleteOldSeasons(currentYear)
        }.map { Unit }
    }

    override suspend fun getNextRaceEvent(): Pair<Race, Boolean>? {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR).toString()
        val races = raceDao.getRacesForSeason(currentYear)
        val now = System.currentTimeMillis()

        // Check all upcoming events (both sprints and races)
        for (race in races) {
            // Check if sprint is next
            if (race.hasSprint()) {
                val sprintEnd = race.getSprintEndTimeMillis()
                if (sprintEnd != null && sprintEnd > now) {
                    return Pair(race, true) // Next event is a sprint
                }
            }

            // Check if race is next
            val raceEnd = race.getRaceEndTimeMillis()
            if (raceEnd > now) {
                return Pair(race, false) // Next event is the main race
            }
        }

        return null // No upcoming events
    }

    override suspend fun getAllRaces(): Result<List<Race>> {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR).toString()
        val races = raceDao.getRacesForSeason(currentYear)
        if (races.isEmpty()) {
            return fetchAndSaveRaceSchedule().map {
                raceDao.getRacesForSeason(currentYear)
            }
        }
        return Result.success(races)
    }
}
