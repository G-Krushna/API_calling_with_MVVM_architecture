package com.example.apicalling

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.apicalling.ui.theme.APICallingTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.KeyboardType
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import coil.compose.AsyncImage
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
//import androidx.compose.material.Icon
import kotlin.math.roundToInt
import androidx.compose.material.icons.filled.StarHalf
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.IconButton
//import androidx.compose.ui.Alignment
import androidx.compose.material.icons.filled.ShoppingCart
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.zIndex
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
//import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import java.text.NumberFormat
import java.util.Locale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.apicalling.data.api.RetrofitClient
import com.example.apicalling.data.repository.ProductRepository
import com.example.apicalling.viewmodel.ProductViewModel
import com.example.apicalling.viewmodel.ProductUIState
import com.example.apicalling.viewmodel.ProductViewModelFactory
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    private val  TAG = "LifeCycle Demo"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "On create Called")
        enableEdgeToEdge()
        setContent {
            APICallingTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val repository =
                        ProductRepository(
                            RetrofitClient.apiService
                        )

                    val factory =
                        ProductViewModelFactory(
                            repository
                        )

                    val viewModel: ProductViewModel =
                        viewModel(factory = factory)

                    ProductScreen(viewModel)
                }
            }
        }
    }
}
@Composable
fun RatingBar(rating: Float) {

    val whole = rating.toInt()
    val decimal = rating - whole

    val fullStars: Int
    val halfStars: Int

    when {
        decimal < 0.3f -> {
            fullStars = whole
            halfStars = 0
        }

        decimal < 0.8f -> {
            fullStars = whole
            halfStars = 1
        }

        else -> {
            fullStars = whole + 1
            halfStars = 0
        }
    }

    val emptyStars = 5 - fullStars - halfStars

    val starColor = when {
        rating < 2f -> Color.Red
        else -> Color(0xFFFFD700) // Gold
    }

    Row {

        // Filled Stars
        repeat(fullStars.coerceAtMost(5)) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = starColor
            )
        }

        // Half Star
        repeat(halfStars) {
            Icon(
                imageVector = Icons.Filled.StarHalf,
                contentDescription = null,
                tint = starColor
            )
        }

        // Empty Stars
        repeat(emptyStars.coerceAtLeast(0)) {
            Icon(
                imageVector = Icons.Outlined.StarOutline,
                contentDescription = null,
                tint = Color.Gray
            )
        }
    }
}
@Composable
fun ProductScreen(
    viewModel: ProductViewModel
) {
    var notificationMessage by remember {
        mutableStateOf<String?>(null)
    }

    var showDetails by remember {
        mutableStateOf(false)
    }
    val snackbarHostState = remember {
        SnackbarHostState()
    }
    val scope = rememberCoroutineScope()

    val state by viewModel
        .uiState
        .collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadProducts()
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier.fillMaxSize()
        ) {

            notificationMessage?.let { message ->

                LaunchedEffect(message) {
                    kotlinx.coroutines.delay(3000)
                    notificationMessage = null
                }

                Card(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(
                            start = 12.dp,
                            end = 12.dp,
                            bottom = 80.dp
                        )
                        .fillMaxWidth()
                        .zIndex(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {

                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = message,
                            color = Color.Black,
                            modifier = Modifier.weight(1f)
                        )

                        if (showDetails) {

                            TextButton(
                                onClick = {
                                    // Navigate to wishlist screen later
                                }
                            ) {

                                Text(
                                    text = "See Details",
                                    color = Color.Blue
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                notificationMessage = null
                            }
                        ) {

                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null,
                                tint = Color.Black
                            )
                        }
                    }
                }
            }



            when(val result = state) {

                is ProductUIState.Loading -> {

                    CircularProgressIndicator(
                        modifier = Modifier.align(
                            Alignment.Center
                        )
                    )
                }

                is ProductUIState.Error -> {

                    Text(
                        text = result.message,
                        modifier = Modifier.align(
                            Alignment.Center
                        )
                    )
                }

                is ProductUIState.Success -> {

                    LazyColumn(
                        modifier = Modifier
                            .padding(paddingValues)
                            .padding(top = 25.dp)
                            .fillMaxSize()
                    ) {

                        items(result.products) { product ->

                            // CARD UI WILL GO HERE
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                elevation = CardDefaults.cardElevation(6.dp)
                            ) {

                                Row(
                                    modifier = Modifier.padding(16.dp)
                                ) {

                                    Box {

                                        AsyncImage(
                                            model = product.image,
                                            contentDescription = product.title,
                                            modifier = Modifier.size(100.dp)
                                        )

                                        var isFavorite by remember {
                                            mutableStateOf(false)
                                        }

                                        IconButton(
                                            onClick = {

                                                isFavorite = !isFavorite

                                                if (isFavorite) {

                                                    notificationMessage = "Item added to Wishlist"

                                                    showDetails = true
                                                }
                                                else {

                                                    notificationMessage = "Item removed from Wishlist"

                                                    showDetails = false
                                                }
                                            },
                                            modifier = Modifier.align(Alignment.TopEnd)
                                        ) {

                                            Icon(
                                                imageVector =
                                                    if (isFavorite)
                                                        Icons.Filled.Favorite
                                                    else
                                                        Icons.Outlined.FavoriteBorder,

                                                contentDescription = null,

                                                tint =
                                                    if (isFavorite)
                                                        Color.Red
                                                    else
                                                        Color.Gray
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    val usdToInr = 95.81

                                    val mrp = (product.price * usdToInr).toInt()

                                    val discountPercent = 20

                                    val sellingPrice =
                                        (mrp * (100 - discountPercent) / 100.0).toInt()

                                    val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

                                    val formattedPrice = formatter.format(sellingPrice).replace("₹", "")
                                    val formattedMrp = formatter.format(mrp).replace("₹", "")

                                    Column {

                                        Text(
                                            text = product.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        //Text("Price: $${product.price}")
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {

                                            Text(
                                                text = "-${discountPercent}%",
                                                color = Color.Red,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp
                                            )

                                            Spacer(modifier = Modifier.width(6.dp))

                                            Text(
                                                text = "₹$formattedPrice",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 22.sp
                                            )
                                        }

                                        Text(
                                            buildAnnotatedString {
                                                append("M.R.P: ")

                                                withStyle(
                                                    SpanStyle(
                                                        color = Color.Gray,
                                                        textDecoration = TextDecoration.LineThrough
                                                    )
                                                ) {
                                                    append("₹$formattedMrp")
                                                }
                                            },
                                            color = Color.Gray,
                                            fontSize = 12.sp
                                        )

                                        Text(
                                            text = "Category: ${product.category}",
                                            color = Color.Gray
                                        )

                                        //Text("ID: ${product.id}")
                                        Spacer(modifier = Modifier.height(4.dp))

                                        RatingBar(product.rating.rate)

                                        Text(
                                            text = "${product.rating.rate}/5 (${product.rating.count} reviews)",
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Button(
                                            onClick = { },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFFFFD700) // Gold
                                            )
                                        ) {

                                            Icon(
                                                imageVector = Icons.Filled.ShoppingCart,
                                                contentDescription = null,
                                                tint = Color.Black
                                            )

                                            Spacer(modifier = Modifier.width(6.dp))

                                            Text(
                                                text = "Add to Cart",
                                                color = Color.Black,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {}
            }

        }

    }
}