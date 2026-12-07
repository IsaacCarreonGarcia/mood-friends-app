package com.example.moodly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape

// Second screen: the history of moods for the last week, month or year.
class HistoryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Reads the saved data from the phone (happens only once)
        loadData(this)

        /*
        Read the extra data that MainActivity sent with putExtra
        The ?: means "if nothing was sent, use Week" (null safety).
         */

        val startPeriod = intent.getStringExtra("PERIOD") ?: "Week"

        setContent {
            MoodlyTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    // finish() closes this screen and goes back to the previous one
                    HistoryScreen(startPeriod = startPeriod, onBack = { finish() })
                }
            }
        }
    }
}

// LAYOUT 2: History screen (a Row of filter buttons on top and a scrolling LazyColumn below)
@Composable
fun HistoryScreen(startPeriod: String, onBack: () -> Unit) {
    // State: the period the user is looking at
    var period by remember { mutableStateOf(startPeriod) }

    val context = LocalContext.current

    // "when" turns the period into a number of days
    val maxDays = when (period) {
        "Week" -> 7
        "Month" -> 30
        else -> 365
    }

    // Build a new list with only the moods that are inside the chosen period
    // Remember: it is calculated again only when the period or the number of entries changes
    val shown = remember(period, moodHistory.size) {
        val list = mutableListOf<MoodEntry>()
        for (entry in moodHistory) {
            if (entry.daysAgo() < maxDays) {
                list.add(entry)
            }
        }
        list
    }

    val counts = remember(shown) {
        val list = mutableListOf<Int>()
        for (mood in moodOptions) {
            var count = 0
            for (entry in shown) {
                if (entry.label == mood.label) {
                    count++
                }
            }
            list.add(count)
        }
        list
    }

    // biggest is the highest count. It starts at 1, so we never divide by zero
    var biggest = 1
    for (count in counts) {
        if (count > biggest) {
            biggest = count
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp)
    ) {
        Text(text = "My mood history", fontSize = 24.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(12.dp))

        // Three buttons side by side. The chosen one is filled, the others only have a border.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (p in listOf("Week", "Month", "Year")) {
                if (p == period) {
                    Button(onClick = { period = p }, modifier = Modifier.weight(1f)) {
                        Text(text = p)
                    }
                } else {
                    OutlinedButton(onClick = { period = p }, modifier = Modifier.weight(1f)) {
                        Text(text = p)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(text = "Moods saved (last $period): ${shown.size}")
        Spacer(modifier = Modifier.height(8.dp))
        /*
        The bar chart: one column for each mood, with a Box as the bar,
        biggest is the highest count. It starts at 1, so we never divide by zero
         */
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            for (i in 0..moodOptions.size - 1) {
                val barHeight = counts[i] * 60 / biggest
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "${counts[i]}")
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .height(barHeight.dp)
                            .background(moodColor(moodOptions[i].label))
                    )
                    Text(text = moodOptions[i].emoji, fontSize = 24.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (shown.size == 0) {
            Text(text = "No moods saved in this period yet")
        }

        // LazyColumn: a scrolling list that only draws the items we can see
        LazyColumn(
            modifier = Modifier.weight(1f),   // takes all the free space above the Back button
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { InsightsCard() }
            item { MoodCalendar() }
            items(shown) { entry ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .border(3.dp, moodColor(entry.label), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = entry.emoji, fontSize = 24.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = entry.label, fontWeight = FontWeight.Bold)
                            Text(text = daysText(entry.daysAgo()))
                            if (entry.note != "") {
                                Text(text = entry.note)
                            }
                            if(entry.tag != "") {
                                Text(text = "#" + entry.tag)
                            }
                        }
                        // Delete this mood from the list and save the change on the phone
                        TextButton(onClick = {
                            moodHistory.remove(entry)
                            saveData(context)
                        }) {
                            Text(text = "Delete")
                        }
                    }
                }
            }
        }

        TextButton(onClick = onBack) {
            Text(text = "Back")
        }
    }
}