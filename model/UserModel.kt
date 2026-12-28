package com.example.cheesebox_individual.model

data class UserModel(
    val id : String = "",
    val email : String = "",
    val firstName : String = "",
    val lName : String = "",
    val role : String = "user",
){
    fun toMap() : Map<String,Any?>{
        return mapOf(
            "firstName" to firstName,
            "lName" to lName,
        )
    }


}
