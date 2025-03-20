package com.example.repradar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.repradar.R

@Composable
fun WelcomeBar(
    userName: String = "User",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(top = 70.dp, start = 10.dp)
            .requiredWidth(width = 360.dp)
            .requiredHeight(height = 54.dp)
    ) {
        ConfigurationSmallCenteredElevationflat(userName = userName)
    }
}

@Composable
fun ConfigurationSmallCenteredElevationflat(
    userName: String = "User",
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.Start),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .requiredWidth(width = 360.dp)
            .requiredHeight(height = 54.dp)
            .background(color = Color(0xfffef7ff))
            .padding(horizontal = 4.dp, vertical = 8.dp)
    ) {
        IconButton(
            onClick = { }
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .requiredSize(size = 48.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(shape = RoundedCornerShape(100.dp))
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(all = 8.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.menu),
                            contentDescription = "Icon",
                            tint = Color(0xff1d1b20))
                    }
                }
            }
        }
        Text(
            text = "Welcome Back, $userName",
            color = Color(0xff1d1b20),
            lineHeight = 1.27.sp,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .requiredWidth(width = 296.dp)
                .wrapContentWidth(Alignment.CenterHorizontally))
    }
}