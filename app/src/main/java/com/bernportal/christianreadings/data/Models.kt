package com.bernportal.christianreadings.data

import org.json.JSONArray
import org.json.JSONObject

enum class TimeAccuracy(val label: String) {
    EXACT("I know my exact time"),
    APPROX("Approximate time"),
    UNKNOWN("I do not know my time")
}

data class PersonalNumber(val label: String, val value: String)

data class Profile(
    val birthName: String = "",
    val year: Int = 0,
    val month: Int = 0,
    val day: Int = 0,
    val currentCity: String = "",
    val currentRegion: String = "",
    val currentCountry: String = "",
    val birthCity: String = "",
    val birthRegion: String = "",
    val birthCountry: String = "",
    val birthLat: Double? = null,
    val birthLon: Double? = null,
    val utcOffset: Double? = null,
    val timeAccuracy: TimeAccuracy = TimeAccuracy.UNKNOWN,
    val hour: Int = 12,
    val minute: Int = 0,
    val currentName: String = "",
    val preferredName: String = "",
    val nickname: String = "",
    val otherNames: String = "",
    val previousNames: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val personalNumbers: List<PersonalNumber> = emptyList()
) {
    val isComplete get() = birthName.isNotBlank() && year > 0 && month > 0 && day > 0
    val firstName get() = (preferredName.ifBlank { birthName }).trim().split(" ").firstOrNull().orEmpty()
    val hasBirthPlace get() = birthLat != null && birthLon != null
    val hasTime get() = timeAccuracy != TimeAccuracy.UNKNOWN
    val canCalcAngles get() = hasTime && hasBirthPlace && utcOffset != null

    fun dobText(): String = "%02d %s %d".format(day, monthNames[month - 1], year)

    fun toJson(): JSONObject = JSONObject().apply {
        put("birthName", birthName); put("year", year); put("month", month); put("day", day)
        put("currentCity", currentCity); put("currentRegion", currentRegion); put("currentCountry", currentCountry)
        put("birthCity", birthCity); put("birthRegion", birthRegion); put("birthCountry", birthCountry)
        birthLat?.let { put("birthLat", it) }; birthLon?.let { put("birthLon", it) }; utcOffset?.let { put("utcOffset", it) }
        put("timeAccuracy", timeAccuracy.name); put("hour", hour); put("minute", minute)
        put("currentName", currentName); put("preferredName", preferredName); put("nickname", nickname)
        put("otherNames", otherNames); put("previousNames", previousNames); put("createdAt", createdAt)
        put("personalNumbers", JSONArray().apply {
            personalNumbers.forEach { put(JSONObject().put("label", it.label).put("value", it.value)) }
        })
    }

    companion object {
        val monthNames = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")

        fun fromJson(o: JSONObject): Profile {
            val nums = mutableListOf<PersonalNumber>()
            o.optJSONArray("personalNumbers")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val n = arr.getJSONObject(i); nums += PersonalNumber(n.optString("label"), n.optString("value"))
                }
            }
            return Profile(
                birthName = o.optString("birthName"), year = o.optInt("year"), month = o.optInt("month"), day = o.optInt("day"),
                currentCity = o.optString("currentCity"), currentRegion = o.optString("currentRegion"), currentCountry = o.optString("currentCountry"),
                birthCity = o.optString("birthCity"), birthRegion = o.optString("birthRegion"), birthCountry = o.optString("birthCountry"),
                birthLat = if (o.has("birthLat")) o.optDouble("birthLat") else null,
                birthLon = if (o.has("birthLon")) o.optDouble("birthLon") else null,
                utcOffset = if (o.has("utcOffset")) o.optDouble("utcOffset") else null,
                timeAccuracy = runCatching { TimeAccuracy.valueOf(o.optString("timeAccuracy")) }.getOrDefault(TimeAccuracy.UNKNOWN),
                hour = o.optInt("hour", 12), minute = o.optInt("minute", 0),
                currentName = o.optString("currentName"), preferredName = o.optString("preferredName"), nickname = o.optString("nickname"),
                otherNames = o.optString("otherNames"), previousNames = o.optString("previousNames"),
                createdAt = o.optLong("createdAt", System.currentTimeMillis()), personalNumbers = nums
            )
        }
    }
}

data class Settings(
    val numerologySystem: String = "Pythagorean",
    val zodiacSystem: String = "Tropical",
    val houseSystem: String = "Whole Sign",
    val readingDepth: Int = 2, // 0 short,1 standard,2 deep,3 full blueprint
    val cinematicIntro: Boolean = true,
    val ambientSound: Boolean = false,
    val animations: Boolean = true,
    val lowPerformance: Boolean = false,
    val aiProfileAccess: Boolean = false,
    val aiJournalAccess: Boolean = false,
    val aiApiKey: String = "",
    val aiModel: String = "claude-sonnet-5-5",
    val dailyReminder: Boolean = false,
    val pin: String = "",
    val yAsVowel: Boolean = false
)

/** A small offline gazetteer used to resolve birth places to coordinates. utc = standard (winter) offset. */
data class City(val name: String, val country: String, val lat: Double, val lon: Double, val utc: Double)

object Cities {
    val list = listOf(
        City("Port Harcourt", "Nigeria", 4.8156, 7.0498, 1.0), City("Lagos", "Nigeria", 6.5244, 3.3792, 1.0),
        City("Abuja", "Nigeria", 9.0765, 7.3986, 1.0), City("Enugu", "Nigeria", 6.4584, 7.5464, 1.0),
        City("Ibadan", "Nigeria", 7.3775, 3.9470, 1.0), City("Kano", "Nigeria", 12.0022, 8.5920, 1.0),
        City("Benin City", "Nigeria", 6.3350, 5.6037, 1.0), City("Owerri", "Nigeria", 5.4840, 7.0351, 1.0),
        City("Accra", "Ghana", 5.6037, -0.1870, 0.0), City("Kumasi", "Ghana", 6.6885, -1.6244, 0.0),
        City("Takoradi", "Ghana", 4.8845, -1.7554, 0.0), City("Tamale", "Ghana", 9.4008, -0.8393, 0.0),
        City("London", "United Kingdom", 51.5074, -0.1278, 0.0), City("Rugby", "United Kingdom", 52.3709, -1.2650, 0.0),
        City("Coventry", "United Kingdom", 52.4068, -1.5197, 0.0), City("Birmingham", "United Kingdom", 52.4862, -1.8904, 0.0),
        City("Manchester", "United Kingdom", 53.4808, -2.2426, 0.0), City("Leicester", "United Kingdom", 52.6369, -1.1398, 0.0),
        City("Leamington Spa", "United Kingdom", 52.2852, -1.5200, 0.0), City("Edinburgh", "United Kingdom", 55.9533, -3.1883, 0.0),
        City("Glasgow", "United Kingdom", 55.8642, -4.2518, 0.0), City("Cardiff", "United Kingdom", 51.4816, -3.1791, 0.0),
        City("Belfast", "United Kingdom", 54.5973, -5.9301, 0.0), City("Dublin", "Ireland", 53.3498, -6.2603, 0.0),
        City("Paris", "France", 48.8566, 2.3522, 1.0), City("Berlin", "Germany", 52.5200, 13.4050, 1.0),
        City("Rome", "Italy", 41.9028, 12.4964, 1.0), City("Madrid", "Spain", 40.4168, -3.7038, 1.0),
        City("Amsterdam", "Netherlands", 52.3676, 4.9041, 1.0), City("Jerusalem", "Israel", 31.7683, 35.2137, 2.0),
        City("Cairo", "Egypt", 30.0444, 31.2357, 2.0), City("Nairobi", "Kenya", -1.2921, 36.8219, 3.0),
        City("Johannesburg", "South Africa", -26.2041, 28.0473, 2.0), City("Cape Town", "South Africa", -33.9249, 18.4241, 2.0),
        City("Kinshasa", "DR Congo", -4.4419, 15.2663, 1.0), City("Douala", "Cameroon", 4.0511, 9.7679, 1.0),
        City("Lomé", "Togo", 6.1319, 1.2228, 0.0), City("Abidjan", "Côte d'Ivoire", 5.3600, -4.0083, 0.0),
        City("Freetown", "Sierra Leone", 8.4657, -13.2317, 0.0), City("Monrovia", "Liberia", 6.3156, -10.8074, 0.0),
        City("Addis Ababa", "Ethiopia", 9.0300, 38.7400, 3.0), City("Kampala", "Uganda", 0.3476, 32.5825, 3.0),
        City("Dubai", "UAE", 25.2048, 55.2708, 4.0), City("Mumbai", "India", 19.0760, 72.8777, 5.5),
        City("Delhi", "India", 28.7041, 77.1025, 5.5), City("Beijing", "China", 39.9042, 116.4074, 8.0),
        City("Hong Kong", "China", 22.3193, 114.1694, 8.0), City("Singapore", "Singapore", 1.3521, 103.8198, 8.0),
        City("Tokyo", "Japan", 35.6762, 139.6503, 9.0), City("Sydney", "Australia", -33.8688, 151.2093, 10.0),
        City("New York", "USA", 40.7128, -74.0060, -5.0), City("Washington DC", "USA", 38.9072, -77.0369, -5.0),
        City("Atlanta", "USA", 33.7490, -84.3880, -5.0), City("Houston", "USA", 29.7604, -95.3698, -6.0),
        City("Chicago", "USA", 41.8781, -87.6298, -6.0), City("Los Angeles", "USA", 34.0522, -118.2437, -8.0),
        City("Toronto", "Canada", 43.6532, -79.3832, -5.0), City("Kingston", "Jamaica", 17.9714, -76.7936, -5.0),
        City("São Paulo", "Brazil", -23.5505, -46.6333, -3.0), City("Mexico City", "Mexico", 19.4326, -99.1332, -6.0)
    )

    fun find(name: String): City? = list.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }
    fun search(q: String): List<City> = if (q.length < 2) emptyList() else list.filter { it.name.contains(q, true) || it.country.contains(q, true) }.take(8)
}
