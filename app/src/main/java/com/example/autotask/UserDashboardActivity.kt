package com.example.autotask

import android.app.Dialog
import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class UserDashboardActivity : AppCompatActivity() {

    // Modelo de datos para las tareas
    data class Objective(val title: String, var isCompleted: Boolean)
    data class Task(
        val title: String,
        val description: String,
        val priority: String,
        var status: String,
        val dueDate: String,
        val objectives: List<Objective>,
        var ticketsCount: Int = 0
    )

    private lateinit var tasksContainer: LinearLayout
    private lateinit var tvTasksHeader: TextView
    private var allTasks = mutableListOf<Task>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_dashboard)

        // 1. Mostrar nombre real del usuario
        val userName = intent.getStringExtra("USER_NAME") ?: "Usuario"
        findViewById<TextView>(R.id.tvWelcomeUser).text = "Bienvenido, $userName"

        tasksContainer = findViewById(R.id.tasksContainer)
        tvTasksHeader = findViewById(R.id.tvTasksHeader)
        val btnExit = findViewById<MaterialButton>(R.id.btnExit)

        // Setup summary cards colors/labels
        setupSummaryCards()

        // 2. Crear datos de ejemplo
        setupSampleData()

        // 3. Configurar Filtros
        findViewById<Chip>(R.id.chipAll).setOnClickListener { filterTasks("Todas") }
        findViewById<Chip>(R.id.chipPending).setOnClickListener { filterTasks("Pendiente") }
        findViewById<Chip>(R.id.chipInProgress).setOnClickListener { filterTasks("En Progreso") }
        findViewById<Chip>(R.id.chipCompleted).setOnClickListener { filterTasks("Completada") }
        findViewById<Chip>(R.id.chipOverdue).setOnClickListener { filterTasks("Vencida") }

        // Cargar todas al inicio
        updateDashboardUI()
        filterTasks("Todas")

        btnExit.setOnClickListener { finish() }
    }

    private fun setupSummaryCards() {
        val cardTotal = findViewById<View>(R.id.cardTotal)
        cardTotal.findViewById<TextView>(R.id.tvSummaryLabel).text = "Total"
        cardTotal.findViewById<View>(R.id.viewAccent).setBackgroundColor(android.graphics.Color.parseColor("#9C27B0")) // Purple

        val cardPending = findViewById<View>(R.id.cardPending)
        cardPending.findViewById<TextView>(R.id.tvSummaryLabel).text = "Pendientes"
        cardPending.findViewById<View>(R.id.viewAccent).setBackgroundColor(android.graphics.Color.parseColor("#FF9800")) // Orange

        val cardInProgress = findViewById<View>(R.id.cardInProgress)
        cardInProgress.findViewById<TextView>(R.id.tvSummaryLabel).text = "En Progreso"
        cardInProgress.findViewById<View>(R.id.viewAccent).setBackgroundColor(android.graphics.Color.parseColor("#2196F3")) // Blue

        val cardCompleted = findViewById<View>(R.id.cardCompleted)
        cardCompleted.findViewById<TextView>(R.id.tvSummaryLabel).text = "Completadas"
        cardCompleted.findViewById<View>(R.id.viewAccent).setBackgroundColor(android.graphics.Color.parseColor("#4CAF50")) // Green

        val cardOverdue = findViewById<View>(R.id.cardOverdue)
        cardOverdue.findViewById<TextView>(R.id.tvSummaryLabel).text = "Vencidas"
        cardOverdue.findViewById<View>(R.id.viewAccent).setBackgroundColor(android.graphics.Color.parseColor("#F44336")) // Red
    }

    private fun updateDashboardUI() {
        findViewById<View>(R.id.cardTotal).findViewById<TextView>(R.id.tvSummaryValue).text = allTasks.size.toString()
        findViewById<View>(R.id.cardPending).findViewById<TextView>(R.id.tvSummaryValue).text = allTasks.count { it.status == "Pendiente" }.toString()
        findViewById<View>(R.id.cardInProgress).findViewById<TextView>(R.id.tvSummaryValue).text = allTasks.count { it.status == "En Progreso" }.toString()
        findViewById<View>(R.id.cardCompleted).findViewById<TextView>(R.id.tvSummaryValue).text = allTasks.count { it.status == "Completada" }.toString()
        findViewById<View>(R.id.cardOverdue).findViewById<TextView>(R.id.tvSummaryValue).text = allTasks.count { it.status == "Vencida" }.toString()
    }

    private fun setupSampleData() {
        val task1 = Task(
            "Migración de Servidores",
            "Migrar todos los servicios al nuevo data center",
            "ALTA", "En Progreso", "24 feb 2026",
            listOf(
                Objective("Hacer backup completo", true),
                Objective("Configurar nuevos servidores", true),
                Objective("Migrar bases de datos", false),
                Objective("Pruebas de funcionamiento", false),
                Objective("Puesta en producción", false)
            ),
            1
        )

        val task2 = Task(
            "Actualización de Seguridad",
            "Implementar nuevas políticas de seguridad",
            "ALTA", "Completada", "14 feb 2026",
            listOf(
                Objective("Auditoría interna", true),
                Objective("Parchear vulnerabilidades", true),
                Objective("Capacitación personal", true)
            ),
            0
        )

        val task3 = Task(
            "Optimización de Base de Datos",
            "Mejorar rendimiento de consultas críticas",
            "MEDIA", "Pendiente", "28 feb 2026",
            listOf(
                Objective("Indexación de tablas", false),
                Objective("Limpieza de logs", false),
                Objective("Revisión de queries", false),
                Objective("Pruebas de carga", false)
            ),
            0
        )

        allTasks.addAll(listOf(task1, task2, task3))
    }

    private fun filterTasks(status: String) {
        val filtered = if (status == "Todas") {
            allTasks
        } else {
            allTasks.filter { it.status == status }
        }
        tvTasksHeader.text = "Tareas del Equipo (${filtered.size})"
        renderTasks(filtered)
    }

    private fun renderTasks(tasks: List<Task>) {
        tasksContainer.removeAllViews()
        for (task in tasks) {
            val taskView = LayoutInflater.from(this).inflate(R.layout.item_task_card, tasksContainer, false)
            
            taskView.findViewById<TextView>(R.id.tvTaskTitle).text = task.title
            taskView.findViewById<TextView>(R.id.tvTaskDesc).text = task.description
            taskView.findViewById<TextView>(R.id.tvDueDate).text = "Vence: ${task.dueDate}${if(task.status == "Vencida") " (Vencida)" else ""}"
            taskView.findViewById<TextView>(R.id.tvPriorityBadge).text = task.priority
            taskView.findViewById<TextView>(R.id.tvStatusBadge).text = task.status
            taskView.findViewById<TextView>(R.id.tvTicketsCount).text = "Tickets: ${task.ticketsCount}"

            val btnObjectives = taskView.findViewById<MaterialButton>(R.id.btnViewObjectives)
            btnObjectives.text = "Ver Objetivos (${task.objectives.size})"
            
            val layoutObjectives = taskView.findViewById<LinearLayout>(R.id.layoutObjectives)
            layoutObjectives.removeAllViews()
            
            for (obj in task.objectives) {
                val objView = LayoutInflater.from(this).inflate(R.layout.item_objective, layoutObjectives, false)
                val checkBox = objView.findViewById<CheckBox>(R.id.checkObjective)
                val tvTitle = objView.findViewById<TextView>(R.id.tvObjectiveTitle)
                val tvPerc = objView.findViewById<TextView>(R.id.tvObjectivePercent)
                
                tvTitle.text = obj.title
                checkBox.isChecked = obj.isCompleted
                
                updateObjectiveUI(obj, tvTitle, tvPerc)

                checkBox.setOnCheckedChangeListener { _, isChecked ->
                    obj.isCompleted = isChecked
                    updateObjectiveUI(obj, tvTitle, tvPerc)
                    updateTaskProgressUI(task, taskView)
                    updateDashboardUI()
                }
                layoutObjectives.addView(objView)
            }

            btnObjectives.setOnClickListener {
                layoutObjectives.visibility = if (layoutObjectives.visibility == View.GONE) View.VISIBLE else View.GONE
            }

            taskView.findViewById<MaterialButton>(R.id.btnCreateTicket).setOnClickListener {
                showCreateTicketDialog(task)
            }

            updateTaskProgressUI(task, taskView)
            tasksContainer.addView(taskView)
        }
    }

    private fun updateObjectiveUI(obj: Objective, tvTitle: TextView, tvPerc: TextView) {
        if (obj.isCompleted) {
            tvTitle.paintFlags = tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            tvTitle.setTextColor(ContextCompat.getColor(this, R.color.status_completed))
            tvPerc.text = "100%"
            tvPerc.setBackgroundResource(R.color.badge_bg_light_green)
            tvPerc.setTextColor(ContextCompat.getColor(this, R.color.status_completed))
        } else {
            tvTitle.paintFlags = tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            tvTitle.setTextColor(ContextCompat.getColor(this, R.color.black))
            tvPerc.text = "0%"
            tvPerc.setBackgroundResource(R.color.badge_bg_light_blue)
            tvPerc.setTextColor(ContextCompat.getColor(this, R.color.primary_blue))
        }
    }

    private fun updateTaskProgressUI(task: Task, taskView: View) {
        val completed = task.objectives.count { it.isCompleted }
        val total = task.objectives.size
        val progress = if (total > 0) (completed * 100) / total else 0
        
        taskView.findViewById<ProgressBar>(R.id.taskProgressBar).progress = progress
        taskView.findViewById<TextView>(R.id.tvProgressPercent).text = "$progress%"


        if (progress == 100 && task.status != "Completada") {
            task.status = "Completada"
            taskView.findViewById<TextView>(R.id.tvStatusBadge).text = task.status
        } else if (progress < 100 && task.status == "Completada") {
            task.status = "En Progreso"
            taskView.findViewById<TextView>(R.id.tvStatusBadge).text = task.status
        }
    }

    private fun showCreateTicketDialog(task: Task) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_create_ticket)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        
        dialog.findViewById<TextView>(R.id.tvRelatedTask).text = task.title
        
        val etTitle = dialog.findViewById<EditText>(R.id.etTicketTitle)
        val etDesc = dialog.findViewById<EditText>(R.id.etTicketDesc)
        
        val urgencySelector = dialog.findViewById<AutoCompleteTextView>(R.id.urgencySelector)
        val levels = arrayOf(
            "Baja - No bloquea el trabajo",
            "Media - Afecta pero hay alternativas",
            "Alta - Bloquea parte del trabajo",
            "Crítica - Bloquea todo el trabajo"
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, levels)
        urgencySelector.setAdapter(adapter)
        
        urgencySelector.setOnClickListener { urgencySelector.showDropDown() }

        dialog.findViewById<ImageView>(R.id.btnCloseDialog).setOnClickListener { dialog.dismiss() }
        dialog.findViewById<Button>(R.id.btnCreateFinal).setOnClickListener {
            val title = etTitle.text.toString().trim()
            val desc = etDesc.text.toString().trim()
            
            if (title.isEmpty()) {
                etTitle.error = "El título es obligatorio"
                return@setOnClickListener
            }
            if (desc.isEmpty()) {
                etDesc.error = "La descripción es obligatoria"
                return@setOnClickListener
            }

            task.ticketsCount++
            Toast.makeText(this, "Ticket creado para ${task.title}", Toast.LENGTH_SHORT).show()
            renderTasks(allTasks)
            dialog.dismiss()
        }
        
        dialog.show()
    }
}
