package com.doomscrolling.app.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete
import com.doomscrolling.app.models.NfcTag

@Dao
interface NfcTagDao {
    @Query("SELECT * FROM nfc_tags")
    suspend fun getAllTags(): List<NfcTag>
    
    @Query("SELECT * FROM nfc_tags WHERE tagId = :tagId LIMIT 1")
    suspend fun getTagById(tagId: String): NfcTag?
    
    @Insert
    suspend fun insertTag(tag: NfcTag): Long
    
    @Delete
    suspend fun deleteTag(tag: NfcTag)
    
    @Query("DELETE FROM nfc_tags")
    suspend fun deleteAllTags()
}
