package com.createfuture.takehome.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.gson.GsonBuilder
import com.createfuture.takehome.R
import com.createfuture.takehome.models.ApiCharacter
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header

class ComposeHomeFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): ComposeView = ComposeView(requireContext()).apply {
        var retrofit = Retrofit.Builder().baseUrl("https://yj8ke8qonl.execute-api.eu-west-1.amazonaws.com").addConverterFactory(GsonConverterFactory.create(GsonBuilder().create())).client(OkHttpClient.Builder().build()).build()
        var service = retrofit.create(Service::class.java)
        var charactersBody = mutableStateOf<List<ApiCharacter>?>(null)

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                var _characters = service.getCharacters("Bearer 754t!si@glcE2qmOFEcN")
                if (_characters.isSuccessful) {
                    charactersBody.value = _characters.body()
                } else {
                    charactersBody.value = emptyList()
                }
            } catch (e: Exception) {
                charactersBody.value = emptyList()
            }
        }

        setContent {
            var searchQuery by remember { mutableStateOf("") }
            var searchType by remember { mutableStateOf("contains") } // "contains" or "startsWith"
            var searchField by remember { mutableStateOf("name") } // "name", "gender", "culture", "born", "died", "playedBy"
            var showFilters by remember { mutableStateOf(false) }

            val filteredCharacters = remember(charactersBody.value, searchQuery, searchType, searchField) {
                charactersBody.value?.filter { character ->
                    if (searchQuery.isEmpty()) return@filter true

                    val searchText = searchQuery.lowercase()
                    val fieldValue = when (searchField) {
                        "name" -> character.name.lowercase()
                        "gender" -> character.gender.lowercase()
                        "culture" -> character.culture.lowercase()
                        "born" -> character.born.lowercase()
                        "died" -> character.died.lowercase()
                        "playedBy" -> character.playedBy.joinToString(" ").lowercase()
                        "aliases" -> character.aliases.joinToString(" ").lowercase()
                        else -> character.name.lowercase()
                    }

                    when (searchType) {
                        "startsWith" -> fieldValue.startsWith(searchText)
                        "contains" -> fieldValue.contains(searchText)
                        else -> fieldValue.contains(searchText)
                    }
                } ?: emptyList()
            }

            Column(modifier = Modifier.fillMaxSize().paint(painterResource(id = R.drawable.img_characters), contentScale = ContentScale.FillBounds)) {

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.7f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search characters...", color = Color.White) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color.White,
                                unfocusedBorderColor = Color.Gray
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))


                        TextButton(
                            onClick = { showFilters = !showFilters },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("${if (showFilters) "Hide" else "Show"} Filters", color = Color.White)
                        }

                        // Filter Options
                        if (showFilters) {
                            Column {
                                Text(
                                    "Search Type:",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    Row(
                                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        RadioButton(
                                            selected = searchType == "contains",
                                            onClick = { searchType = "contains" },
                                            colors = androidx.compose.material3.RadioButtonDefaults.colors(selectedColor = Color.White)
                                        )
                                        Text(
                                            "Contains",
                                            color = Color.White,
                                            modifier = Modifier.clickable { searchType = "contains" }
                                        )
                                    }
                                    Row(
                                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        RadioButton(
                                            selected = searchType == "startsWith",
                                            onClick = { searchType = "startsWith" },
                                            colors = androidx.compose.material3.RadioButtonDefaults.colors(selectedColor = Color.White)
                                        )
                                        Text(
                                            "Starts With",
                                            color = Color.White,
                                            modifier = Modifier.clickable { searchType = "startsWith" }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    "Search In:",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                val searchFields = listOf(
                                    "name" to "Name",
                                    "gender" to "Gender",
                                    "culture" to "Culture",
                                    "born" to "Born",
                                    "died" to "Died",
                                    "playedBy" to "Played By",
                                    "aliases" to "Aliases"
                                )

                                searchFields.chunked(2).forEach { rowFields ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        rowFields.forEach { (field, label) ->
                                            Row(
                                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                RadioButton(
                                                    selected = searchField == field,
                                                    onClick = { searchField = field },
                                                    colors = androidx.compose.material3.RadioButtonDefaults.colors(selectedColor = Color.White)
                                                )
                                                Text(
                                                    label,
                                                    color = Color.White,
                                                    modifier = Modifier.clickable { searchField = field }
                                                )
                                            }
                                        }
                                        if (rowFields.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Button(
                                    onClick = {
                                        searchQuery = ""
                                        searchType = "contains"
                                        searchField = "name"
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Clear Search")
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    when {
                        charactersBody.value == null -> {

                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                                CircularProgressIndicator(color = Color.White)
                            }
                        }
                        charactersBody.value!!.isEmpty() -> {

                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                                Text("Failed to load characters", color = Color.White, fontSize = 16.sp)
                            }
                        }
                        filteredCharacters.isEmpty() -> {

                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                                Text("No characters found matching your search", color = Color.White, fontSize = 16.sp)
                            }
                        }
                        else -> {

                            Text(
                                "Found ${filteredCharacters.size} character${if (filteredCharacters.size == 1) "" else "s"}",
                                color = Color.White,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(16.dp)
                            )


                            for (character in filteredCharacters) {
                                CharacterCard(character = character)
                            }
                        }
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @androidx.compose.runtime.Composable
    private fun CharacterCard(character: ApiCharacter) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.6f))
        ) {
            Row(modifier = Modifier.padding(16.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = character.name, color = Color.White, fontSize = 18.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))

                    Row {
                        Text(text = "Culture: ", color = Color.White, fontSize = 14.sp)
                        Text(text = character.culture, color = Color.White, fontSize = 14.sp)
                    }

                    Row {
                        Text("Born: ", color = Color.White, fontSize = 14.sp)
                        Text(text = character.born, color = Color.White, fontSize = 14.sp)
                    }

                    Row {
                        Text(text = "Died: ", color = Color.White, fontSize = 14.sp)
                        Text(text = character.died, color = Color.White, fontSize = 14.sp)
                    }

                    if (character.playedBy.isNotEmpty()) {
                        Row {
                            Text(text = "Played by: ", color = Color.White, fontSize = 14.sp)
                            Text(text = character.playedBy.joinToString(", "), color = Color.White, fontSize = 14.sp)
                        }
                    }

                    if (character.aliases.isNotEmpty()) {
                        Row {
                            Text(text = "Aliases: ", color = Color.White, fontSize = 14.sp)
                            Text(text = character.aliases.joinToString(", "), color = Color.White, fontSize = 14.sp)
                        }
                    }
                }

                Column {
                    Text("Seasons: ", color = Color.White, fontSize = 14.sp)
                    val seasons = character.tvSeries.joinToString { season ->
                        when (season) {
                            "Season 1" -> "I"
                            "Season 2" -> "II"
                            "Season 3" -> "III"
                            "Season 4" -> "IV"
                            "Season 5" -> "V"
                            "Season 6" -> "VI"
                            "Season 7" -> "VII"
                            "Season 8" -> "VIII"
                            else -> season
                        }
                    }
                    Text(seasons, color = Color.White, fontSize = 14.sp)
                }
            }
        }
    }
}

interface Service {
    @GET("/characters")
    suspend fun getCharacters(@Header("Authorization") token: String): Response<List<ApiCharacter>>
}