package com.example.viewmodel

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.viewmodel.ui.theme.viewmodelTheme
import kotlinx.coroutines.launch


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { viewmodelTheme { TodoScreen() } }
    }
}

class TodoViewModel(application: Application): AndroidViewModel(application) {
    private val dao = TodoDatabase.getInstance(application).todoDao()

    val todos: LiveData<List<Todo>> = dao.getAllTodos().asLiveData()

    fun insert(todo: Todo) = viewModelScope.launch {
        dao.insert(todo)
    }

    fun update(todo: Todo) = viewModelScope.launch {
        dao.update(todo)
    }

    fun delete(todo: Todo) = viewModelScope.launch {
        dao.delete(todo)
    }

    fun deleteSelected(list: List<Todo>) = viewModelScope.launch {
        list.forEach { dao.delete(it) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreen( viewmodel: TodoViewModel = viewModel()) {
    val todos by viewmodel.todos.observeAsState(emptyList())
    val (text, setText) = remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("오늘 할 일 (MVVM)") }) },
        floatingActionButton = { 
            Row(
                modifier = Modifier.padding(end = 16.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FloatingActionButton(onClick = {
                    val t = text.trim()
                    if (t.isNotEmpty()) {
                        viewmodel.insert(Todo(title=t))
                        setText("")
                    }
                }) { Text("+") }

                FloatingActionButton(onClick = {
                    viewmodel.deleteSelected(todos.filter { it.selected })
                }) { Text("-") }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(24.dp))

            OutlinedTextField(
                value = text,
                onValueChange = setText,
                placeholder = { Text("새로운 할일") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            if (todos.isEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        "할 일이 없습니다. 추가해보세요!",
                        modifier = Modifier.padding(8.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    itemsIndexed(todos) { _, todo ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = todo.selected,
                                onCheckedChange = { checked ->
                                    viewmodel.update(todo.copy(selected = checked))
                                }
                            )
                            Text(
                                    text = todo.title,
                                    modifier = Modifier.weight(1f),
                                    textDecoration = if (todo.selected) TextDecoration.LineThrough else null
                                ) 
                        }
                        HorizontalDivider(color = Color.LightGray, thickness = 1.dp)
                    }
                }
            }
        }
    }
}
