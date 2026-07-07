package com.example.data

import org.json.JSONArray
import org.json.JSONObject

data class Experience(
    val id: String = java.util.UUID.randomUUID().toString(),
    val jobTitle: String = "",
    val company: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val description: String = ""
) {
    fun toJsonObject(): JSONObject {
        return JSONObject().apply {
            put("id", id)
            put("jobTitle", jobTitle)
            put("company", company)
            put("startDate", startDate)
            put("endDate", endDate)
            put("description", description)
        }
    }

    companion object {
        fun fromJsonObject(obj: JSONObject): Experience {
            return Experience(
                id = obj.optString("id", ""),
                jobTitle = obj.optString("jobTitle", ""),
                company = obj.optString("company", ""),
                startDate = obj.optString("startDate", ""),
                endDate = obj.optString("endDate", ""),
                description = obj.optString("description", "")
            )
        }

        fun fromJsonArray(jsonStr: String): List<Experience> {
            val list = mutableListOf<Experience>()
            if (jsonStr.isEmpty() || jsonStr == "null") return list
            try {
                val arr = JSONArray(jsonStr)
                for (i in 0 until arr.length()) {
                    list.add(fromJsonObject(arr.getJSONObject(i)))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return list
        }

        fun toJsonArray(list: List<Experience>): String {
            val arr = JSONArray()
            list.forEach { arr.put(it.toJsonObject()) }
            return arr.toString()
        }
    }
}

data class Education(
    val id: String = java.util.UUID.randomUUID().toString(),
    val degree: String = "",
    val school: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val gpa: String = "",
    val description: String = ""
) {
    fun toJsonObject(): JSONObject {
        return JSONObject().apply {
            put("id", id)
            put("degree", degree)
            put("school", school)
            put("startDate", startDate)
            put("endDate", endDate)
            put("gpa", gpa)
            put("description", description)
        }
    }

    companion object {
        fun fromJsonObject(obj: JSONObject): Education {
            return Education(
                id = obj.optString("id", ""),
                degree = obj.optString("degree", ""),
                school = obj.optString("school", ""),
                startDate = obj.optString("startDate", ""),
                endDate = obj.optString("endDate", ""),
                gpa = obj.optString("gpa", ""),
                description = obj.optString("description", "")
            )
        }

        fun fromJsonArray(jsonStr: String): List<Education> {
            val list = mutableListOf<Education>()
            if (jsonStr.isEmpty() || jsonStr == "null") return list
            try {
                val arr = JSONArray(jsonStr)
                for (i in 0 until arr.length()) {
                    list.add(fromJsonObject(arr.getJSONObject(i)))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return list
        }

        fun toJsonArray(list: List<Education>): String {
            val arr = JSONArray()
            list.forEach { arr.put(it.toJsonObject()) }
            return arr.toString()
        }
    }
}

data class Skill(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String = "",
    val category: String = "Technical" // e.g., Technical, Soft Skills, Languages
) {
    fun toJsonObject(): JSONObject {
        return JSONObject().apply {
            put("id", id)
            put("name", name)
            put("category", category)
        }
    }

    companion object {
        fun fromJsonObject(obj: JSONObject): Skill {
            return Skill(
                id = obj.optString("id", ""),
                name = obj.optString("name", ""),
                category = obj.optString("category", "Technical")
            )
        }

        fun fromJsonArray(jsonStr: String): List<Skill> {
            val list = mutableListOf<Skill>()
            if (jsonStr.isEmpty() || jsonStr == "null") return list
            try {
                val arr = JSONArray(jsonStr)
                for (i in 0 until arr.length()) {
                    list.add(fromJsonObject(arr.getJSONObject(i)))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return list
        }

        fun toJsonArray(list: List<Skill>): String {
            val arr = JSONArray()
            list.forEach { arr.put(it.toJsonObject()) }
            return arr.toString()
        }
    }
}

data class Project(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String = "",
    val role: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val description: String = "",
    val url: String = ""
) {
    fun toJsonObject(): JSONObject {
        return JSONObject().apply {
            put("id", id)
            put("title", title)
            put("role", role)
            put("startDate", startDate)
            put("endDate", endDate)
            put("description", description)
            put("url", url)
        }
    }

    companion object {
        fun fromJsonObject(obj: JSONObject): Project {
            return Project(
                id = obj.optString("id", ""),
                title = obj.optString("title", ""),
                role = obj.optString("role", ""),
                startDate = obj.optString("startDate", ""),
                endDate = obj.optString("endDate", ""),
                description = obj.optString("description", ""),
                url = obj.optString("url", "")
            )
        }

        fun fromJsonArray(jsonStr: String): List<Project> {
            val list = mutableListOf<Project>()
            if (jsonStr.isEmpty() || jsonStr == "null") return list
            try {
                val arr = JSONArray(jsonStr)
                for (i in 0 until arr.length()) {
                    list.add(fromJsonObject(arr.getJSONObject(i)))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return list
        }

        fun toJsonArray(list: List<Project>): String {
            val arr = JSONArray()
            list.forEach { arr.put(it.toJsonObject()) }
            return arr.toString()
        }
    }
}
