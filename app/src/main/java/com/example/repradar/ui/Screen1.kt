package com.example.repradar.ui
import android.media.tv.TvContract.Channels.Logo
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.Image
//import androidx.compose.foundation.layout.FlowRowScopeInstance.align
import com.example.repradar.R
import androidx.compose.ui.layout.ContentScale

@Composable
fun SearchBar(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color(0xffece6f0),
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 16.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Find a Task",
                color = Color(0xff49454f),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Preview(widthDp = 360, heightDp = 56)
@Composable
private fun SearchBarPreview() {
    SearchBar()
}


@Composable
fun KeyboardPicker(modifier: Modifier = Modifier) {
    Column(
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.Top),
        modifier = modifier
            .requiredWidth(width = 328.dp)
            .requiredHeight(height = 243.dp)
            .clip(shape = RoundedCornerShape(28.dp))
            .background(color = Color(0xffece6f0))
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.Start),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp,
                    end = 24.dp,
                    top = 24.dp)
        ) {
            Text(
                text = "Alarm",
                color = Color(0xff49454f),
                lineHeight = 1.33.sp,
                style = MaterialTheme.typography.labelMedium)
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .weight(weight = 1f)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                modifier = Modifier
                    .fillMaxWidth()
                    .requiredHeight(height = 95.dp)
                    .padding(horizontal = 24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(weight = 1f)
                ) {
                    SelectedTrue(
                        modifier = Modifier
                            .weight(weight = 0.5f))
                    Text(
                        text = ":",
                        color = Color(0xff1d1b20),
                        textAlign = TextAlign.Center,
                        lineHeight = 1.12.sp,
                        style = TextStyle(
                            fontSize = 57.sp),
                        modifier = Modifier
                            .requiredWidth(width = 24.dp)
                            .requiredHeight(height = 72.dp)
                            .wrapContentHeight(align = Alignment.CenterVertically))
                    SelectedFalse(
                        modifier = Modifier
                            .weight(weight = 0.5f))
                }
                AMPMFalseStateEnabled()
            }
        }
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp,
                    end = 24.dp,
                    bottom = 20.dp)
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
                                painter = painterResource(id = R.drawable.clock),
                                contentDescription = "Icon",
                                tint = Color(0xff49454f))
                        }
                    }
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start)
            ) {
                TextButton(
                    onClick = { },
                    shape = RoundedCornerShape(100.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .requiredHeight(height = 40.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .requiredHeight(height = 40.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxSize()
                        ) {
                            Text(
                                text = "Cancel",
                                color = Color(0xff65558f),
                                textAlign = TextAlign.Center,
                                lineHeight = 1.43.sp,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier
                                    .wrapContentHeight(align = Alignment.CenterVertically))
                        }
                    }
                }
                TextButton(
                    onClick = { },
                    shape = RoundedCornerShape(100.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .requiredHeight(height = 40.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .requiredHeight(height = 40.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxSize()
                        ) {
                            Text(
                                text = "OK",
                                color = Color(0xff65558f),
                                textAlign = TextAlign.Center,
                                lineHeight = 1.43.sp,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier
                                    .wrapContentHeight(align = Alignment.CenterVertically))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SelectedTrue(modifier: Modifier = Modifier) {
    Column(
        verticalArrangement = Arrangement.spacedBy(7.dp, Alignment.Top),
        modifier = modifier
            .fillMaxWidth()
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .requiredHeight(height = 72.dp)
                .clip(shape = RoundedCornerShape(8.dp))
                .background(color = Color(0xffeaddff))
//                .border(border = BorderStroke(2.dp, Color(0xff65558f)),
//                    shape = RoundedCornerShape(8.dp))
                .padding(horizontal = 16.dp,
                    vertical = 9.dp)
        ) {
            Text(
                text = "08",
                color = Color(0xff4f378a),
                textAlign = TextAlign.Center,
                lineHeight = 1.16.sp,
                style = MaterialTheme.typography.displayMedium,
                modifier = Modifier
                    .wrapContentHeight(align = Alignment.CenterVertically))
            Box(
                modifier = Modifier
                    .requiredWidth(width = 2.dp)
                    .requiredHeight(height = 42.dp)
                    .background(color = Color(0xff65558f)))
        }
        Text(
            text = "Hour",
            color = Color(0xff49454f),
            lineHeight = 1.33.sp,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier
                .fillMaxWidth())
    }
}

@Composable
fun SelectedFalse(modifier: Modifier = Modifier) {
    Column(
        verticalArrangement = Arrangement.spacedBy(7.dp, Alignment.Top),
        modifier = modifier
            .fillMaxWidth()
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .requiredHeight(height = 72.dp)
                .clip(shape = RoundedCornerShape(8.dp))
                .background(color = Color(0xffe6e0e9))
                .padding(horizontal = 16.dp,
                    vertical = 9.dp)
        ) {
            Text(
                text = "00",
                color = Color(0xff1d1b20),
                textAlign = TextAlign.Center,
                lineHeight = 1.16.sp,
                style = MaterialTheme.typography.displayMedium,
                modifier = Modifier
                    .wrapContentHeight(align = Alignment.CenterVertically))
        }
        Text(
            text = "Minute",
            color = Color(0xff49454f),
            lineHeight = 1.33.sp,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier
                .fillMaxWidth())
    }
}

@Composable
fun AMPMFalseStateEnabled(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .requiredWidth(width = 52.dp)
            .requiredHeight(height = 72.dp)
            .clip(shape = RoundedCornerShape(8.dp))
            .background(color = Color(0xffece6f0))
//            .border(border = BorderStroke(1.dp, Color(0xff79747e)),
//                shape = RoundedCornerShape(8.dp))
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .weight(weight = 0.5f)
                .background(color = Color(0xffffd8e4))
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp,
                        vertical = 8.dp)
            ) {
                Text(
                    text = "AM",
                    color = Color(0xff633b48),
                    textAlign = TextAlign.Center,
                    lineHeight = 1.5.sp,
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.15.sp))
            }
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .weight(weight = 0.5f)
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp,
                        vertical = 8.dp)
            ) {
                Text(
                    text = "PM",
                    color = Color(0xff49454f),
                    textAlign = TextAlign.Center,
                    lineHeight = 1.5.sp,
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.15.sp))
            }
        }
    }
}

@Preview(widthDp = 328, heightDp = 243)
@Composable
private fun KeyboardPickerPreview() {
    KeyboardPicker(Modifier)
}

@Composable
fun WelcomeBar(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(top = 70.dp, start = 10.dp)
            .requiredWidth(width = 360.dp)
            .requiredHeight(height = 54.dp)
    ) {
        ConfigurationSmallCenteredElevationflat()
    }
}


@Composable
fun ConfigurationSmallCenteredElevationflat(modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.Start),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .requiredWidth(width = 360.dp)
            .requiredHeight(height = 54.dp)
            .background(color = Color(0xfffef7ff))
            .padding(horizontal = 4.dp,
                vertical = 8.dp)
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
            text = "Welcome Back, Pearl ",
            color = Color(0xff1d1b20),
            lineHeight = 1.27.sp,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
                .requiredWidth(width = 296.dp)
                .wrapContentWidth(Alignment.CenterHorizontally))
    }
}

@Preview(widthDp = 360, heightDp = 54)
@Composable
private fun WelcomeBarPreview() {
    WelcomeBar(Modifier)
}

@Composable
fun Logo(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "logo",
            modifier = Modifier
                .requiredWidth(75.dp)
                .requiredHeight(75.dp)
                .align(Alignment.TopEnd)
                .padding(10.dp)
        )
    }
}

@Preview(widthDp = 51, heightDp = 50)
@Composable
private fun LogoPreview() {
    Logo(Modifier)
}

