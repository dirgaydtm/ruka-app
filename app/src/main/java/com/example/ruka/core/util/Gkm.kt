package com.example.ruka.core.util

/** "GKM 3.1" -> "3.1". Names that don't follow the GKM pattern are returned as-is. */
fun gkmCode(name: String): String = name.trim().removePrefix("GKM").trim().ifEmpty { name }

/** "GKM 3.1" -> 3, "GKM 1" -> 1, anything else -> null. */
fun gkmFloor(name: String): Int? = gkmCode(name).substringBefore('.').toIntOrNull()
