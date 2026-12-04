package com.mycompany.ntwelcomeloginscreen.data.local

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

/**Turns passwords into salted hashes. Used by Register and login. Prototype level only.*/
object PasswordHasher {

    //Registering: returns"salt:hash" to save in users.passwordHash
    fun hash(password: String):String{
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        val saltText = Base64.getEncoder().encodeToString(salt)
        return saltText +":" + sha256(saltText + password)
    }

    //Login: does the typed password match what we saved
    fun matches(password: String, stored: String): Boolean{
        val parts = stored.split(":")
        if(parts.size!=2) return false
        return sha256(parts[0] + password) == parts[1]
    }

    private fun sha256(text:String):String{
        val bytes = MessageDigest.getInstance("SHA-256").digest(text.toByteArray())
        return bytes.joinToString("") {"%02x".format(it)}
    }

}