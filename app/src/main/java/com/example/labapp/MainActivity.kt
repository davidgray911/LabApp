package com.example.labapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = AppDatabase.getDatabase(this) // Łączymy z bazą
        setContent {
            LabAppTheme {
                MainApp(db.personDao())
            }
        }
    }
}

// Główna nawigacja
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(dao: PersonDao) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { BottomNavigationBar(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") { HomeScreen(navController) }
            composable("add") { AddPersonScreen(navController, dao) }
            composable("list") { ListPersonScreen(dao) }
            composable("delete") { DeletePersonScreen(dao) }
        }
    }
}

// Dolny Pasek Nawigacji (Wymóg z instrukcji)
@Composable
fun BottomNavigationBar(navController: NavController) {
    val items = listOf(
        NavigationItem("Dodaj", "add", Icons.Default.Add),
        NavigationItem("Lista", "list", Icons.Default.List),
        NavigationItem("Usuń", "delete", Icons.Default.Delete)
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        // Przycisk Home
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") },
            selected = currentRoute == "home",
            onClick = { navController.navigate("home") }
        )
        // Pozostałe przyciski
        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
                selected = currentRoute == item.route,
                onClick = { navController.navigate(item.route) }
            )
        }
    }
}

data class NavigationItem(val label: String, val route: String, val icon: ImageVector)

// --- EKRAN 1: EKRAN GŁÓWNY (3 przyciski) ---
@Composable
fun HomeScreen(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Zarządzanie Osobami", fontSize = 24.sp, modifier = Modifier.padding(20.dp))

        Button(onClick = { navController.navigate("add") }, modifier = Modifier.width(200.dp)) {
            Text("Dodaj Osobę")
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(onClick = { navController.navigate("list") }, modifier = Modifier.width(200.dp)) {
            Text("Wyświetl Listę")
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(onClick = { navController.navigate("delete") }, modifier = Modifier.width(200.dp)) {
            Text("Usuń Osobę")
        }
    }
}

// --- EKRAN 2: DODAWANIE OSOBY ---
@Composable
fun AddPersonScreen(navController: NavController, dao: PersonDao) {
    var fName by remember { mutableStateOf("") }
    var lName by remember { mutableStateOf("") }
    var bDate by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Dodaj nową osobę", fontSize = 20.sp)

        // Pola formularza (Wymagane w instrukcji)
        OutlinedTextField(value = fName, onValueChange = { fName = it }, label = { Text("Imię") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = lName, onValueChange = { lName = it }, label = { Text("Nazwisko") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = bDate, onValueChange = { bDate = it }, label = { Text("Data urodzenia") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Telefon") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("E-mail") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Adres") }, modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            if (fName.isNotEmpty() && lName.isNotEmpty()) {
                scope.launch {
                    dao.insertPerson(Person(0, fName, lName, bDate, phone, email, address))
                    Toast.makeText(context, "Zapisano!", Toast.LENGTH_SHORT).show()
                    navController.popBackStack() // Wróć do poprzedniego ekranu
                }
            } else {
                Toast.makeText(context, "Wpisz imię i nazwisko", Toast.LENGTH_SHORT).show()
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("ZAPISZ")
        }
    }
}

// --- EKRAN 3: LISTA OSÓB ---
@Composable
fun ListPersonScreen(dao: PersonDao) {
    // Pobieranie danych "na żywo" z bazy
    val people by dao.getAllPeople().collectAsState(initial = emptyList())

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Lista Osób", fontSize = 22.sp, modifier = Modifier.padding(bottom = 8.dp))

        LazyColumn {
            items(people) { person ->
                Card(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(text = "${person.firstName} ${person.lastName}", style = MaterialTheme.typography.titleMedium)
                        Text(text = "Tel: ${person.phone}, Email: ${person.email}")
                        Text(text = "Adres: ${person.address}")
                    }
                }
            }
        }
    }
}

// --- EKRAN 4: USUWANIE OSÓB ---
@Composable
fun DeletePersonScreen(dao: PersonDao) {
    val people by dao.getAllPeople().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Kliknij, aby usunąć", fontSize = 22.sp, color = MaterialTheme.colorScheme.error)

        LazyColumn {
            items(people) { person ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                        .clickable {
                            scope.launch { dao.deletePerson(person) }
                        },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "${person.firstName} ${person.lastName} (USUŃ)", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

// Prosty motyw (żeby nie było błędów importu)
@Composable
fun LabAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(content = content)
}