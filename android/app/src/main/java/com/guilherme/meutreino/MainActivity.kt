package com.guilherme.meutreino

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.guilherme.meutreino.data.Exercicio
import com.guilherme.meutreino.data.PesoHistorico
import com.guilherme.meutreino.data.Treino
import com.guilherme.meutreino.ui.TreinoViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: TreinoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                MeuTreinoApp(viewModel)
            }
        }
    }
}

fun formatarPeso(peso: Double): String =
    if (peso % 1.0 == 0.0) peso.toInt().toString()
    else peso.toString().replace('.', ',')

fun formatarData(millis: Long): String =
    SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).format(Date(millis))

fun parsePeso(texto: String): Double? =
    texto.trim().replace(',', '.').toDoubleOrNull()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeuTreinoApp(viewModel: TreinoViewModel) {
    var tela by remember { mutableStateOf("treinos") } // treinos | treino | exercicio
    var treinoSel by remember { mutableStateOf<Treino?>(null) }
    var exercicioSel by remember { mutableStateOf<Exercicio?>(null) }

    when (tela) {
        "treinos" -> TelaTreinos(
            viewModel = viewModel,
            onAbrirTreino = { treinoSel = it; tela = "treino" }
        )
        "treino" -> {
            val treino = treinoSel
            if (treino != null) {
                TelaTreino(
                    viewModel = viewModel,
                    treino = treino,
                    onVoltar = { tela = "treinos"; treinoSel = null },
                    onAbrirExercicio = { exercicioSel = it; tela = "exercicio" }
                )
            }
        }
        "exercicio" -> {
            val exercicio = exercicioSel
            val treino = treinoSel
            if (exercicio != null && treino != null) {
                TelaExercicio(
                    viewModel = viewModel,
                    treino = treino,
                    exercicio = exercicio,
                    onVoltar = { tela = "treino"; exercicioSel = null }
                )
            }
        }
    }
}

// ---------- Tela 1: lista de treinos ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaTreinos(viewModel: TreinoViewModel, onAbrirTreino: (Treino) -> Unit) {
    val treinos by viewModel.treinos.collectAsState(initial = emptyList())
    var mostrarDialog by remember { mutableStateOf(false) }
    var treinoEditar by remember { mutableStateOf<Treino?>(null) }
    var treinoExcluir by remember { mutableStateOf<Treino?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meu Treino") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { treinoEditar = null; mostrarDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Novo treino")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (treinos.isEmpty()) {
                item {
                    Text(
                        "Nenhum treino ainda. Toque em + para criar o Treino A, B, C…",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            items(treinos) { treino ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onAbrirTreino(treino) },
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(treino.nome, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            if (treino.tipo.isNotBlank()) {
                                Text(treino.tipo, style = MaterialTheme.typography.bodyMedium)
                            }
                            if (treino.anotacoes.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(treino.anotacoes, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        IconButton(onClick = { treinoEditar = treino; mostrarDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar treino")
                        }
                    }
                }
            }
            // Espaço livre no fim da lista para o botão + não cobrir os ícones ao rolar.
            item { Spacer(Modifier.height(88.dp)) }
        }
    }

    if (mostrarDialog) {
        DialogTreino(
            treino = treinoEditar,
            onDismiss = { mostrarDialog = false },
            onSalvar = { nome, tipo, anotacoes ->
                if (treinoEditar == null) viewModel.adicionarTreino(nome, tipo, anotacoes)
                else viewModel.atualizarTreino(treinoEditar!!.copy(nome = nome, tipo = tipo, anotacoes = anotacoes))
                mostrarDialog = false
            },
            onExcluir = if (treinoEditar == null) null else {
                { mostrarDialog = false; treinoExcluir = treinoEditar }
            }
        )
    }

    treinoExcluir?.let { treino ->
        AlertDialog(
            onDismissRequest = { treinoExcluir = null },
            title = { Text("Excluir ${treino.nome}?") },
            text = { Text("Os exercícios e o histórico de peso desse treino também serão apagados.") },
            confirmButton = {
                TextButton(onClick = { viewModel.excluirTreino(treino); treinoExcluir = null }) { Text("Excluir") }
            },
            dismissButton = {
                TextButton(onClick = { treinoExcluir = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun DialogTreino(
    treino: Treino?,
    onDismiss: () -> Unit,
    onSalvar: (nome: String, tipo: String, anotacoes: String) -> Unit,
    onExcluir: (() -> Unit)? = null
) {
    var nome by remember { mutableStateOf(treino?.nome ?: "") }
    var tipo by remember { mutableStateOf(treino?.tipo ?: "") }
    var anotacoes by remember { mutableStateOf(treino?.anotacoes ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (treino == null) "Novo treino" else "Editar treino") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome (ex.: Treino A)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = tipo, onValueChange = { tipo = it }, label = { Text("Tipo (ex.: Costas/bíceps)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = anotacoes, onValueChange = { anotacoes = it }, label = { Text("Anotações do treino") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                if (onExcluir != null) {
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = onExcluir) {
                        Text("Excluir treino", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            Button(enabled = nome.isNotBlank(), onClick = { onSalvar(nome, tipo, anotacoes) }) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

// ---------- Tela 2: exercícios de um treino ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaTreino(
    viewModel: TreinoViewModel,
    treino: Treino,
    onVoltar: () -> Unit,
    onAbrirExercicio: (Exercicio) -> Unit
) {
    val exercicios by viewModel.exerciciosDoTreino(treino.id).collectAsState(initial = emptyList())
    var mostrarDialog by remember { mutableStateOf(false) }
    var exercicioEditar by remember { mutableStateOf<Exercicio?>(null) }
    var exercicioExcluir by remember { mutableStateOf<Exercicio?>(null) }

    BackHandler(onBack = onVoltar)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${treino.nome} — ${treino.tipo}") },
                navigationIcon = {
                    IconButton(onClick = onVoltar) { Icon(Icons.Default.ArrowBack, contentDescription = "Voltar") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { exercicioEditar = null; mostrarDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Novo exercício")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (treino.anotacoes.isNotBlank()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(treino.anotacoes, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            if (exercicios.isEmpty()) {
                item { Text("Nenhum exercício ainda. Toque em + para adicionar.") }
            }
            items(exercicios) { exercicio ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onAbrirExercicio(exercicio) },
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(exercicio.nome, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${exercicio.series}/${exercicio.repeticoes} séries/reps",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (exercicio.anotacoes.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(exercicio.anotacoes, style = MaterialTheme.typography.bodySmall, maxLines = 3)
                            }
                        }
                        IconButton(onClick = { exercicioEditar = exercicio; mostrarDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar exercício")
                        }
                    }
                }
            }
            // Espaço livre no fim da lista para o botão + não cobrir os ícones ao rolar.
            item { Spacer(Modifier.height(88.dp)) }
        }
    }

    if (mostrarDialog) {
        DialogExercicio(
            exercicio = exercicioEditar,
            onDismiss = { mostrarDialog = false },
            onSalvar = { nome, series, reps, anotacoes ->
                if (exercicioEditar == null) {
                    viewModel.adicionarExercicio(treino.id, nome, series, reps, anotacoes)
                } else {
                    viewModel.atualizarExercicio(
                        exercicioEditar!!.copy(nome = nome, series = series, repeticoes = reps, anotacoes = anotacoes)
                    )
                }
                mostrarDialog = false
            },
            onExcluir = if (exercicioEditar == null) null else {
                { mostrarDialog = false; exercicioExcluir = exercicioEditar }
            }
        )
    }

    exercicioExcluir?.let { exercicio ->
        AlertDialog(
            onDismissRequest = { exercicioExcluir = null },
            title = { Text("Excluir ${exercicio.nome}?") },
            text = { Text("O histórico de peso desse exercício também será apagado.") },
            confirmButton = {
                TextButton(onClick = { viewModel.excluirExercicio(exercicio); exercicioExcluir = null }) { Text("Excluir") }
            },
            dismissButton = { TextButton(onClick = { exercicioExcluir = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
fun DialogExercicio(
    exercicio: Exercicio?,
    onDismiss: () -> Unit,
    onSalvar: (nome: String, series: Int, reps: Int, anotacoes: String) -> Unit,
    onExcluir: (() -> Unit)? = null
) {
    var nome by remember { mutableStateOf(exercicio?.nome ?: "") }
    var series by remember { mutableStateOf(exercicio?.series?.toString() ?: "3") }
    var reps by remember { mutableStateOf(exercicio?.repeticoes?.toString() ?: "10") }
    var anotacoes by remember { mutableStateOf(exercicio?.anotacoes ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (exercicio == null) "Novo exercício" else "Editar exercício") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome do exercício") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = series, onValueChange = { series = it.filter { c -> c.isDigit() } },
                        label = { Text("Séries") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true, modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = reps, onValueChange = { reps = it.filter { c -> c.isDigit() } },
                        label = { Text("Reps") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true, modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(value = anotacoes, onValueChange = { anotacoes = it }, label = { Text("Anotações / dicas de execução") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                if (onExcluir != null) {
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = onExcluir) {
                        Text("Excluir exercício", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = nome.isNotBlank() && (series.toIntOrNull() ?: 0) > 0 && (reps.toIntOrNull() ?: 0) > 0,
                onClick = { onSalvar(nome, series.toInt(), reps.toInt(), anotacoes) }
            ) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

// ---------- Tela 3: detalhe do exercício + histórico de peso ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaExercicio(
    viewModel: TreinoViewModel,
    treino: Treino,
    exercicio: Exercicio,
    onVoltar: () -> Unit
) {
    val pesos by viewModel.pesosDoExercicio(exercicio.id).collectAsState(initial = emptyList())
    var pesoTexto by remember { mutableStateOf("") }
    var obsTexto by remember { mutableStateOf("") }
    var anotacoes by remember { mutableStateOf(exercicio.anotacoes) }
    var pesoExcluir by remember { mutableStateOf<PesoHistorico?>(null) }

    // Se o exercício for editado em outra tela, mantém o campo sincronizado na primeira vez.
    // (O campo é editável aqui e salvo pelo botão abaixo.)

    BackHandler(onBack = onVoltar)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(exercicio.nome) },
                navigationIcon = {
                    IconButton(onClick = onVoltar) { Icon(Icons.Default.ArrowBack, contentDescription = "Voltar") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("${treino.nome} — ${treino.tipo}", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "${exercicio.series}/${exercicio.repeticoes} séries/reps",
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    if (pesos.isNotEmpty()) "Último peso: ${formatarPeso(pesos.first().pesoKg)} kg em ${formatarData(pesos.first().dataMillis)}"
                    else "Ainda sem peso registrado.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Registrar peso de hoje", fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = pesoTexto, onValueChange = { pesoTexto = it },
                                label = { Text("Peso (kg)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true, modifier = Modifier.weight(1f)
                            )
                            Button(
                                enabled = parsePeso(pesoTexto) != null,
                                onClick = {
                                    parsePeso(pesoTexto)?.let {
                                        viewModel.registrarPeso(exercicio.id, it, obsTexto)
                                        pesoTexto = ""; obsTexto = ""
                                    }
                                }
                            ) { Text("Salvar") }
                        }
                        OutlinedTextField(
                            value = obsTexto, onValueChange = { obsTexto = it },
                            label = { Text("Observação (opcional, ex.: hard)") },
                            singleLine = true, modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                Text("Histórico de peso", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            if (pesos.isEmpty()) {
                item { Text("Nenhum registro ainda.") }
            }
            items(pesos) { peso ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${formatarPeso(peso.pesoKg)} kg", fontWeight = FontWeight.Bold)
                            Text(formatarData(peso.dataMillis), style = MaterialTheme.typography.bodySmall)
                            if (peso.observacao.isNotBlank()) {
                                Text(peso.observacao, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        IconButton(onClick = { pesoExcluir = peso }) {
                            Icon(Icons.Default.Delete, contentDescription = "Excluir peso")
                        }
                    }
                }
            }

            item {
                Text("Anotações", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = anotacoes, onValueChange = { anotacoes = it },
                    label = { Text("Dicas, execução, lembretes…") },
                    modifier = Modifier.fillMaxWidth(), minLines = 4
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    enabled = anotacoes != exercicio.anotacoes,
                    onClick = { viewModel.atualizarExercicio(exercicio.copy(anotacoes = anotacoes)) }
                ) { Text("Salvar anotações") }
            }

            item { Spacer(Modifier.height(32.dp)) }
        }
    }

    pesoExcluir?.let { peso ->
        AlertDialog(
            onDismissRequest = { pesoExcluir = null },
            title = { Text("Excluir esse peso?") },
            text = { Text("${formatarPeso(peso.pesoKg)} kg em ${formatarData(peso.dataMillis)}") },
            confirmButton = {
                TextButton(onClick = { viewModel.excluirPeso(peso); pesoExcluir = null }) { Text("Excluir") }
            },
            dismissButton = { TextButton(onClick = { pesoExcluir = null }) { Text("Cancelar") } }
        )
    }
}
