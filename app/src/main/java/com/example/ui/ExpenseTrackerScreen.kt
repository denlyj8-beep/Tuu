package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Category
import com.example.data.Expense
import com.example.ui.components.*
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val MONTHS = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseTrackerScreen(
    viewModel: ExpenseViewModel,
    modifier: Modifier = Modifier
) {
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle()
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()
    val categories by viewModel.allCategories.collectAsStateWithLifecycle()
    val expenses by viewModel.currentMonthExpenses.collectAsStateWithLifecycle()
    val stats by viewModel.monthlyStats.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(0) } // 0 = Expenses, 1 = Analytics
    var showAddExpenseDialog by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var expenseToEdit by remember { mutableStateOf<Expense?>(null) }

    val sdf = remember { SimpleDateFormat("MMM dd, yyyy", Locale.US) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BentoBg,
        topBar = {
            Column(modifier = Modifier.background(BentoBg)) {
                // Header (App Bar)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(BentoSecondaryContainer, shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menu",
                                tint = BentoText,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = "Monthly Expenses",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = BentoText
                        )
                    }

                    // User Initials Avatar
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(BentoPrimaryContainer, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "JD",
                            fontWeight = FontWeight.Bold,
                            color = BentoPurpleDark,
                            fontSize = 14.sp
                        )
                    }
                }

                // Calendar Month Selector (Bento Pill Style)
                Surface(
                    color = BentoSecondaryContainer,
                    shape = RoundedCornerShape(100.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewModel.previousMonth() }) {
                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = "Previous Month",
                                tint = BentoPurpleDark
                            )
                        }

                        Text(
                            text = "${MONTHS[selectedMonth]} $selectedYear",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BentoPurpleDark
                        )

                        IconButton(onClick = { viewModel.nextMonth() }) {
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Next Month",
                                tint = BentoPurpleDark
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Tab Selector (Overview / Analytics)
                PrimaryTabRow(
                    selectedTabIndex = activeTab,
                    containerColor = BentoBg,
                    contentColor = BentoText
                ) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Dashboard,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = if (activeTab == 0) BentoPurpleDark else BentoText.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Overview",
                                    fontWeight = if (activeTab == 0) FontWeight.Bold else FontWeight.Medium,
                                    color = if (activeTab == 0) BentoPurpleDark else BentoText.copy(alpha = 0.6f)
                                )
                            }
                        }
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.PieChart,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = if (activeTab == 1) BentoPurpleDark else BentoText.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Analytics",
                                    fontWeight = if (activeTab == 1) FontWeight.Bold else FontWeight.Medium,
                                    color = if (activeTab == 1) BentoPurpleDark else BentoText.copy(alpha = 0.6f)
                                )
                            }
                        }
                    )
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddExpenseDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null, tint = Color.White) },
                text = { Text("Add Expense", color = Color.White, fontWeight = FontWeight.Bold) },
                containerColor = BentoPurpleDark,
                shape = RoundedCornerShape(20.dp)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                0 -> {
                    // Overview Tab View
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Bento Row 1: Total Spent Hero Card
                        item {
                            Card(
                                shape = RoundedCornerShape(28.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = BentoPrimaryContainer
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .padding(24.dp)
                                        .fillMaxWidth()
                                ) {
                                    Text(
                                        text = "TOTAL SPENT - ${MONTHS[selectedMonth].uppercase(Locale.US).take(3)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = BentoPurpleDark.copy(alpha = 0.7f),
                                        letterSpacing = 1.sp,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                    Text(
                                        text = String.format(Locale.US, "₹%,.2f", stats.totalSpent),
                                        style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                                        color = BentoPurpleDark,
                                        letterSpacing = (-1).sp
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Surface(
                                        color = Color(0xFFC4EED0),
                                        shape = RoundedCornerShape(100.dp),
                                        modifier = Modifier.align(Alignment.Start)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ArrowDownward,
                                                contentDescription = null,
                                                tint = Color(0xFF006E1C),
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "Active Budget Tracking",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF006E1C)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Bento Row 2: Categories (Small Bento Grid)
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                val topCategories = stats.categoryTotals.sortedByDescending { it.totalAmount }.take(2)
                                
                                if (topCategories.isNotEmpty()) {
                                    topCategories.forEach { spending ->
                                        val catColor = parseHexColor(spending.category.colorHex)
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(130.dp)
                                                .clip(RoundedCornerShape(24.dp))
                                                .background(BentoSecondaryContainer)
                                                .padding(16.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxSize(),
                                                verticalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .background(
                                                            color = catColor.copy(alpha = 0.15f),
                                                            shape = RoundedCornerShape(12.dp)
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = getIconByName(spending.category.iconName),
                                                        contentDescription = spending.category.name,
                                                        tint = catColor,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                
                                                Column {
                                                    Text(
                                                        text = spending.category.name,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = String.format(Locale.US, "₹%.2f", spending.totalAmount),
                                                        style = MaterialTheme.typography.titleLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = BentoText
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    // If only 1 category exists, add a placeholder as the second item
                                    if (topCategories.size == 1) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(130.dp)
                                                .clip(RoundedCornerShape(24.dp))
                                                .background(BentoSecondaryContainer)
                                                .padding(16.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxSize(),
                                                verticalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .background(
                                                            color = Color(0xFFE8DEF8),
                                                            shape = RoundedCornerShape(12.dp)
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.DirectionsCar,
                                                        contentDescription = null,
                                                        tint = BentoPurpleDark,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                
                                                Column {
                                                    Text(
                                                        text = "Transport",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Text(
                                                        text = "₹0.00",
                                                        style = MaterialTheme.typography.titleLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = BentoText
                                                    )
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    // Draw beautiful fallback placeholders from the HTML Design
                                    listOf(
                                        Triple("Groceries", "₹0.00", Icons.Default.Restaurant),
                                        Triple("Transport", "₹0.00", Icons.Default.DirectionsCar)
                                    ).forEach { item ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(130.dp)
                                                .clip(RoundedCornerShape(24.dp))
                                                .background(BentoSecondaryContainer)
                                                .padding(16.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxSize(),
                                                verticalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .background(
                                                            color = BentoPrimaryContainer,
                                                            shape = RoundedCornerShape(12.dp)
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = item.third,
                                                        contentDescription = null,
                                                        tint = BentoPurpleDark,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                
                                                Column {
                                                    Text(
                                                        text = item.first,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Text(
                                                        text = item.second,
                                                        style = MaterialTheme.typography.titleLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = BentoText
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Bento Row 3: Blue Custom Add Action
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(BentoBlueContainer)
                                    .clickable { showAddCategoryDialog = true }
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .background(Color.White, shape = CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = "Add category",
                                                tint = BentoBlueText,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Text(
                                            text = "Add Custom Label",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF001D35)
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = null,
                                        tint = BentoBlueText
                                    )
                                }
                            }
                        }

                        // Recent Transactions List Heading
                        item {
                            Text(
                                text = "Recent Outflow Log",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BentoText,
                                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                            )
                        }

                        if (expenses.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(BentoSecondaryContainer.copy(alpha = 0.5f))
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No expenses logged yet. Tap '+' to begin.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = BentoText.copy(alpha = 0.5f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            items(expenses, key = { it.id }) { expense ->
                                val matchedCategory = categories.find { it.name == expense.categoryName }
                                val categoryColor = matchedCategory?.colorHex ?: "#9E9E9E"
                                val categoryIcon = matchedCategory?.iconName ?: "category"

                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = BentoSecondaryContainer
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { expenseToEdit = expense }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Left: Category Icon Box
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .background(
                                                    color = parseHexColor(categoryColor).copy(alpha = 0.15f),
                                                    shape = RoundedCornerShape(12.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = getIconByName(categoryIcon),
                                                contentDescription = expense.categoryName,
                                                tint = parseHexColor(categoryColor),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        // Middle Info
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = expense.description,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                color = BentoText
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = expense.categoryName,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = parseHexColor(categoryColor),
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "•",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = BentoText.copy(alpha = 0.4f)
                                                )
                                                Text(
                                                    text = sdf.format(Date(expense.dateMillis)),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = BentoText.copy(alpha = 0.5f)
                                                )
                                            }
                                        }

                                        // Right Price and Delete action
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Text(
                                                text = String.format(Locale.US, "-₹%.2f", expense.amount),
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.error,
                                                textAlign = TextAlign.End
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            IconButton(
                                                onClick = { viewModel.deleteExpense(expense) },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DeleteOutline,
                                                    contentDescription = "Delete Expense",
                                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Analytics Tab View (Modular Bento Boxes)
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Donut Distribution Card (Bento Box styled exactly like HTML trend card but for donuts)
                        item {
                            Card(
                                shape = RoundedCornerShape(28.dp),
                                border = BorderStroke(1.dp, BentoBorder),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Category Distribution",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = BentoText
                                        )
                                        Icon(
                                            imageVector = Icons.Default.PieChart,
                                            contentDescription = null,
                                            tint = BentoText.copy(alpha = 0.6f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    DonutChart(
                                        categoryTotals = stats.categoryTotals,
                                        totalSpent = stats.totalSpent
                                    )
                                }
                            }
                        }

                        // Daily Spending Trend Chart Card (Sleek Bento Box layout)
                        item {
                            Card(
                                shape = RoundedCornerShape(28.dp),
                                border = BorderStroke(1.dp, BentoBorder),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                )
                            ) {
                                TrendChart(dailyTrend = stats.dailyTrend)
                            }
                        }

                        // Category breakdown summary list
                        if (stats.categoryTotals.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Monthly Breakdown",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoText,
                                    modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                                )
                            }

                            items(stats.categoryTotals) { totalItem ->
                                val cat = totalItem.category
                                val color = parseHexColor(cat.colorHex)
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = BentoSecondaryContainer
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .background(
                                                        color = color.copy(alpha = 0.15f),
                                                        shape = RoundedCornerShape(12.dp)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = getIconByName(cat.iconName),
                                                    contentDescription = cat.name,
                                                    tint = color,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = cat.name,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = BentoText
                                                )
                                                Text(
                                                    text = String.format(Locale.US, "%.1f%% of total", totalItem.percentage),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = BentoText.copy(alpha = 0.5f)
                                                )
                                            }
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = String.format(Locale.US, "₹%.2f", totalItem.totalAmount),
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = BentoText
                                            )
                                            if (cat.name !in Category.DEFAULT_CATEGORIES.map { it.name }) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                IconButton(
                                                    onClick = { viewModel.deleteCategory(cat) },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.DeleteOutline,
                                                        contentDescription = "Delete Category",
                                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal dialogues
    if (showAddExpenseDialog) {
        AddEditExpenseDialog(
            expenseToEdit = null,
            categories = categories,
            onDismiss = { showAddExpenseDialog = false },
            onSave = { amount, description, categoryName, dateMillis ->
                viewModel.addExpense(amount, description, categoryName, dateMillis)
                showAddExpenseDialog = false
            }
        )
    }

    if (expenseToEdit != null) {
        AddEditExpenseDialog(
            expenseToEdit = expenseToEdit,
            categories = categories,
            onDismiss = { expenseToEdit = null },
            onSave = { amount, description, categoryName, dateMillis ->
                expenseToEdit?.let {
                    viewModel.updateExpense(it.id, amount, description, categoryName, dateMillis)
                }
                expenseToEdit = null
            }
        )
    }

    if (showAddCategoryDialog) {
        AddCategoryDialog(
            onDismiss = { showAddCategoryDialog = false },
            onSave = { name, colorHex, iconName ->
                viewModel.addCategory(name, colorHex, iconName)
                showAddCategoryDialog = false
            }
        )
    }
}
