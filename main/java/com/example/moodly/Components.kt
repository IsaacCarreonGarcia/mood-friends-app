package com.example.moodly

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// A circle with a colored ring (the color is the mood) and the first letter of the name
@Composable
fun MoodAvatar(name: String, label:String, size: Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .border(3.dp, moodColor(label), CircleShape)
            .padding(5.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.take(1).uppercase(),
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.4f).sp
        )
    }
}

// a card with simple facts about the user's mood. remember: calculated again only when the history size changes
@Composable
fun InsightsCard() {
    val streak = remember (moodHistory.size){ currentStreak() }
    val common = remember (moodHistory.size) { mostCommonMood() }
    val bestDay = remember (moodHistory.size) { bestWeekday() }
    val reason = remember(moodHistory.size) { bestReason() }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Your insights", fontWeight = FontWeight.Bold)
            Text(text = "Streak: $streak days")
            Text(text = "Most common mood (30 days): $common")
            Text(text = "Happiest day: $bestDay")

            if (reason != "") {
                Text(text = "You feel good most when: $reason")
            }
        }
    }
}

// A calendar of the last 5 weeks: one colored square for each day. the last square is today
@Composable
fun MoodCalendar() {
    // remember: calculated again only when the history size changes
    val labels = remember(moodHistory.size) {
        val list = mutableListOf<String>()
        for(i in 0..34) {
            list.add(moodOfDay(34-i)) // i = 0 is 34 days ago, i = 34 is today
        }
        list
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Last 5 weeks", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            for (row in 0..4) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (col in 0..6) {
                        val label = labels[row * 7 + col]
                        // grey if nothing was saved that day
                        val color = if (label == "") {
                            MaterialTheme.colorScheme.surfaceVariant
                        } else {
                            moodColor(label)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)   // makes the box a square
                                .clip(RoundedCornerShape(6.dp))
                                .background(color)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            // The legend: what each colour means
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (mood in moodOptions) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(moodColor(mood.label))
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = mood.label, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}