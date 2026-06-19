package com.example.mycredman

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface PasskeyDao {
    @Insert
    fun insert(passkey: PasskeyEntity)

    @Query("SELECT * FROM passkeys WHERE rpId = :requestRpId")
    fun getPasskeysByRpId(requestRpId: String): List<PasskeyEntity>
    
    @Query("SELECT * FROM passkeys WHERE rpId = :requestRpId AND credentialId = :credentialId")
    fun getPasskey(requestRpId: String, credentialId: ByteArray): PasskeyEntity?

    @Query("SELECT * FROM passkeys")
    fun getAllPasskeys(): List<PasskeyEntity>

    @Query("DELETE FROM passkeys WHERE rpId = :requestRpId AND credentialId = :credentialId")
    fun deletePasskey(requestRpId: String, credentialId: ByteArray)
}
