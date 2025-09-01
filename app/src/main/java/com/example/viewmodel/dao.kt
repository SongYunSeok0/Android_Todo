package com.example.viewmodel

import android.content.Context
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Ignore
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "user",
    indices = [Index(value = ["email"], unique = true)],
    //foreignKeys = [ForeignKey(
    //        entity = Todo::class,
    //        parentColumns = ["id"],
    //        childColumns = ["teamId"],
    //        onDelete = androidx.room.ForeignKey.CASCADE
    //    )
    //]
)

data class User(
    @PrimaryKey(autoGenerate = true) val uid: Int = 0,
    val name: String,
    val email: String,
){
    @Ignore val tempData: String = ""
}

@Entity(tableName = "todo_table")
data class Todo(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String, 
    val selected: Boolean = false)

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Query("SELECT * FROM user WHERE uid = :uid")
    suspend fun getUser(uid: Int): User

    @Delete
    suspend fun deleteUser(user: User)
}

@Dao
interface TodoDao {
    @Query("SELECT * FROM todo_table ORDER BY id DESC")
    fun getAllTodos(): Flow<List<Todo>>

    @Insert
    suspend fun insert(todo: Todo)

    @Update
    suspend fun update(todo: Todo)

    @Delete
    suspend fun delete(todo: Todo) 
}

@Database(entities = [Todo::class, User::class], version = 1)
abstract class TodoDatabase: RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun todoDao(): TodoDao

    companion object {
        @Volatile private var INSTANCE: TodoDatabase? = null

        fun getInstance(context: Context): TodoDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TodoDatabase::class.java,
                    "todo_db"
                ).build().also { INSTANCE = it }
            }
    }
}