package com.example.labapp

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// 1. Tabela (Definicja Osoby - pola z instrukcji)
@Entity(tableName = "people")
data class Person(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val firstName: String,
    val lastName: String,
    val birthDate: String,
    val phone: String,
    val email: String,
    val address: String
)

// 2. DAO (Obsługa bazy - Dodaj, Usuń, Pobierz)
@Dao
interface PersonDao {
    @Query("SELECT * FROM people")
    fun getAllPeople(): Flow<List<Person>>

    @Insert
    suspend fun insertPerson(person: Person)

    @Delete
    suspend fun deletePerson(person: Person)
}

// 3. Baza Danych (Konfiguracja)
@Database(entities = [Person::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun personDao(): PersonDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "people_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}