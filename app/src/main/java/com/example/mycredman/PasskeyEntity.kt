package com.example.mycredman

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "passkeys")
data class PasskeyEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val rpId: String,
    val credentialId: ByteArray,
    val userName: String,
    val keyAlias: String
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as PasskeyEntity

        if (id != other.id) return false
        if (rpId != other.rpId) return false
        if (!credentialId.contentEquals(other.credentialId)) return false
        if (userName != other.userName) return false
        if (keyAlias != other.keyAlias) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + rpId.hashCode()
        result = 31 * result + credentialId.contentHashCode()
        result = 31 * result + userName.hashCode()
        result = 31 * result + keyAlias.hashCode()
        return result
    }
}
