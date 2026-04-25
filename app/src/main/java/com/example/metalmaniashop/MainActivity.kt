package com.example.metalmaniashop

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MetalmaniaApp()
        }
    }
}

data class Product(
    val id: Int,
    val name: String,
    val band: String,
    val price: Double,
    val image: Int,
    val category: String,
    val description: String
)

val products = listOf(
    Product(1, "Rammstein Sehnsucht", "RAMMSTEIN", 59.0, R.drawable.product_rammstein, "T-Shirt", "Dark industrial design"),
    Product(2, "Metallica Hoodie", "METALLICA", 89.0, R.drawable.product_metallica, "Hoodie", "Classic metal hoodie"),
    Product(3, "Nargaroth T-Shirt", "NARGAROTH", 59.0, R.drawable.product_nargaroth, "T-Shirt", "Raw black metal vibe"),
    Product(4, "Slayer Reign Tee", "SLAYER", 55.0, R.drawable.product_slayer, "T-Shirt", "Aggressive thrash style"),
    Product(5, "KoRn Vintage Tee", "KORN", 60.0, R.drawable.product_korn, "T-Shirt", "Nu metal classic"),
    Product(6, "Mayhem Deathcrush", "MAYHEM", 65.0, R.drawable.product_mayhem, "T-Shirt", "Black metal legend"),
    Product(7, "Burzum Filosofem", "BURZUM", 70.0, R.drawable.product_burzum, "T-Shirt", "Minimal dark aesthetic"),
    Product(8, "Iron Maiden Hoodie", "IRON MAIDEN", 95.0, R.drawable.product_maiden, "Hoodie", "Iconic Eddie design"),
    Product(9, "Pantera Strength Tee", "PANTERA", 58.0, R.drawable.product_pantera, "T-Shirt", "Heavy groove metal"),
    Product(10, "Slipknot Chaos Tee", "SLIPKNOT", 62.0, R.drawable.product_slipknot, "T-Shirt", "Masked madness"),
    Product(11, "Darkthrone Black Tee", "DARKTHRONE", 66.0, R.drawable.product_darkthrone, "T-Shirt", "True Norwegian black metal"),
    Product(12, "Gojira Minimal Tee", "GOJIRA", 64.0, R.drawable.product_gojira, "T-Shirt", "Modern metal design")
)

object CartManager {
    var cartItems = mutableStateOf(listOf<Product>())


    fun add(product: Product) {
        cartItems.value = cartItems.value + product
    }
    fun remove(product: Product) {
        cartItems.value = cartItems.value - product
    }
    fun total(): Double {
        return cartItems.value.sumOf { it.price }
    }
}

@Composable
fun MetalmaniaApp() {
    MaterialTheme {
        AppNavigation()
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(navController)
        }

        composable(
            route = "details/{productId}",
            arguments = listOf(navArgument("productId") { type = NavType.IntType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt("productId") ?: 0
            DetailsScreen(navController, productId)
        }

        composable("cart") {
            CartScreen(navController)
        }
    }
}

@Composable
fun BackgroundLayout(content: @Composable BoxScope.() -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_forest),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
        )

        content()
    }
}

@Composable
fun Header(navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(86.dp)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("☰", color = Color.White, fontSize = 28.sp)

        Image(
            painter = painterResource(id = R.drawable.logo_metalmania),
            contentDescription = "Home",
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clickable {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }
                },
            contentScale = ContentScale.Fit
        )

        Text("⌕", color = Color.White, fontSize = 30.sp)
    }
}

@Composable
fun BottomBar(navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(Color.Black.copy(alpha = 0.85f))
            .padding(horizontal = 22.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("☰", color = Color.White, fontSize = 30.sp)
        Text("♱", color = Color.White, fontSize = 32.sp)

        Text(
            "🛍",
            color = Color.White,
            fontSize = 32.sp,
            modifier = Modifier.clickable {
                navController.navigate("cart")
            }
        )

        Text("☠", color = Color.White, fontSize = 32.sp)
        Text("🔗", color = Color.White, fontSize = 28.sp)
    }
}

@Composable
fun HomeScreen(navController: NavController) {
    var searchText by remember { mutableStateOf("") }
    var selectedBand by remember { mutableStateOf("ALL") }

    val heroWords = listOf(
        "ELECTRIC GUITARS",
        "BLACK MERCH",
        "DARK STYLE",
        "METAL SHOP"
    )

    var heroIndex by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(2500)
            heroIndex = (heroIndex + 1) % heroWords.size
        }
    }

    val filteredProducts = products.filter {
        val matchesSearch =
            it.name.contains(searchText, ignoreCase = true) ||
                    it.band.contains(searchText, ignoreCase = true) ||
                    it.category.contains(searchText, ignoreCase = true)

        val matchesBand = selectedBand == "ALL" || it.band == selectedBand

        matchesSearch && matchesBand
    }

    BackgroundLayout {
        Column(modifier = Modifier.fillMaxSize()) {
            Header(navController)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(125.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = heroWords[heroIndex],
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }

            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                placeholder = {
                    Text("Search band", color = Color.LightGray)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.Gray,
                    cursorColor = Color.White
                )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    "ALL",
                    "SLAYER",
                    "KORN",
                    "METALLICA",
                    "RAMMSTEIN",
                    "NARGAROTH",
                    "MAYHEM",
                    "BURZUM",
                    "PANTERA"
                ).map { band ->
                    BandButton(
                        title = band,
                        selected = selectedBand == band,
                        onClick = { selectedBand = band }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            ) {
                items(filteredProducts) { product ->
                    ProductCard(product = product) {
                        navController.navigate("details/${product.id}")
                    }
                }
            }

            BottomBar(navController)
        }
    }
}

@Composable
fun BandButton(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) Color(0xFF8B0000) else Color.Black.copy(alpha = 0.6f),
        label = "bandButtonColor"
    )

    Text(
        text = title,
        color = Color.White,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        modifier = Modifier
            .background(backgroundColor, RoundedCornerShape(8.dp))
            .border(1.dp, Color.White, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    )
}

@Composable
fun ProductCard(product: Product, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp)
            .border(1.dp, Color.White)
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Image(
            painter = painterResource(id = product.image),
            contentDescription = product.name,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = product.name.uppercase(),
            color = Color.White,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = product.band,
            color = Color.LightGray,
            fontSize = 13.sp
        )

        Text(
            text = "${product.price} ₾",
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun DetailsScreen(navController: NavController, productId: Int) {
    val context = LocalContext.current
    val product = products.find { it.id == productId }

    if (product == null) {
        BackgroundLayout {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Product not found", color = Color.White)
            }
        }
        return
    }

    BackgroundLayout {
        Column(modifier = Modifier.fillMaxSize()) {
            Header(navController)

            Image(
                painter = painterResource(id = product.image),
                contentDescription = product.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(12.dp)
                    .border(1.dp, Color.White),
                contentScale = ContentScale.Fit
            )

            Text(
                text = product.name.uppercase(),
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 18.dp)
            )

            Text(
                text = product.description,
                color = Color.LightGray,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
            )

            Text(
                text = "${product.price} ₾",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 18.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(
                    onClick = {
                        CartManager.add(product)
                        showToast(context, "${product.name} added to cart")
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color.Black
                    )
                ) {
                    Text("ADD TO CART")
                }

                OutlinedButton(
                    onClick = {
                        shareProduct(context, product)
                    },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White
                    )
                ) {
                    Text("SHARE")
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            BottomBar(navController)
        }
    }
}

@Composable
fun CartScreen(navController: NavController) {
    val cartItems = CartManager.cartItems.value
    val subtotal = CartManager.total()
    val shipping = if (cartItems.isEmpty()) 0.0 else 6.0
    val total = subtotal + shipping

    BackgroundLayout {
        Column(modifier = Modifier.fillMaxSize()) {
            Header(navController)

            Text(
                text = "YOUR SACRIFICE",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("PRODUCT", color = Color.White, fontSize = 12.sp)
                Text("PRICE", color = Color.White, fontSize = 12.sp)
                Text("TOTAL", color = Color.White, fontSize = 12.sp)
            }

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(cartItems) { product ->
                    CartItem(product)
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 26.dp, vertical = 10.dp)
            ) {
                PriceRow("Subtotal", subtotal)
                PriceRow("Standard Shipping", shipping)

                Divider(
                    color = Color.White,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                PriceRow("Total", total)

                Button(
                    onClick = { },
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(top = 10.dp)
                        .border(1.dp, Color.White, RoundedCornerShape(4.dp)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White
                    )
                ) {
                    Text("ORDER NOW")
                }
            }

            BottomBar(navController)
        }
    }
}

@Composable
fun CartItem(product: Product) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .border(1.dp, Color.White)
            .background(Color.Black.copy(alpha = 0.55f))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = product.image),
            contentDescription = product.name,
            modifier = Modifier
                .size(62.dp)
                .border(1.dp, Color.White),
            contentScale = ContentScale.Fit
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp)
        ) {
            Text(
                text = product.band,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = product.category,
                color = Color.White,
                fontSize = 10.sp
            )

            Text(
                text = "${product.price} ₾",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = "REMOVE",
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .border(1.dp, Color.White, RoundedCornerShape(4.dp))
                .background(Color(0xFF8B0000), RoundedCornerShape(4.dp))
                .clickable {
                    CartManager.remove(product)
                }
                .padding(horizontal = 8.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun PriceRow(title: String, price: Double) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, color = Color.White, fontSize = 16.sp)

        Text(
            text = "${price} ₾",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

fun showToast(context: Context, text: String) {
    Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
}

fun shareProduct(context: Context, product: Product) {
    val intent = Intent(Intent.ACTION_SEND)
    intent.type = "text/plain"
    intent.putExtra(
        Intent.EXTRA_TEXT,
        "Check this product: ${product.name}, price: ${product.price} ₾"
    )
    context.startActivity(Intent.createChooser(intent, "Share product"))
}