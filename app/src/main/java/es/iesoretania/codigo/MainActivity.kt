// paquete donde se encuentra nuestra aplicacion
package es.iesoretania.codigo

// importamos las librerias de android y compose para que todo funcione
import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
// importamos nuestras propias clases de producto e item del carrito
import es.iesoretania.codigo.clases.ItemCarrito
import es.iesoretania.codigo.clases.Producto
import es.iesoretania.codigo.ui.theme.CodigoTheme

// clase principal que arranca la aplicacion en el movil
class MainActivity : ComponentActivity() {
    // metodo que se ejecuta al crear la actividad
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // permite que el diseño use toda la pantalla hasta los bordes
        enableEdgeToEdge()
        // define el contenido visual usando compose
        setContent {
            // aplicamos el tema visual de la aplicacion
            CodigoTheme {
                // estructura base que llena toda la pantalla
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // llamamos a nuestra funcion principal pasando el espaciado interno
                    Pantalla(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

// anotacion para evitar avisos sobre el formato de los numeros
@SuppressLint("DefaultLocale")
@Composable
fun Pantalla(modifier: Modifier = Modifier) {
    // definimos colores personalizados que usaremos en la interfaz
    val purpleLight = Color(0xFFEDE7F6)
    val pinkLight = Color(0xFFFCE4EC)
    val greenText = Color(0xFF2E7D32)

    // creamos la lista de productos disponibles que no va a cambiar
    val listaProductosDisponibles = remember {
        mutableStateListOf(
            Producto(1, "teclado mecanico", 89.99),
            Producto(2, "monitor 27 pulgadas", 299.99),
            Producto(3, "auriculares bluetooth", 79.99),
            Producto(4, "raton gaming", 45.50),
            Producto(5, "alfombrilla xl", 19.99)
        )
    }

    // lista que guarda los productos que vamos añadiendo al carrito
    val listaCarritoCompra = remember {
        mutableStateListOf<ItemCarrito>()
    }

    // estado para guardar lo que el usuario escribe en el cuadro de texto
    var codigoInput by remember { mutableStateOf("") }
    // estado para guardar el codigo que se ha aplicado oficialmente
    var codigoAplicadoActual by remember { mutableStateOf("") }

    // calculamos el subtotal sumando el precio por la cantidad de cada item
    val subTotal by remember {
        derivedStateOf {
            listaCarritoCompra.sumOf { it.producto.precioUnitario * it.cantidad }
        }
    }

    // variable que nos dice si el descuento es valido segun el codigo escrito
    val descuentoAplicado by remember {
        derivedStateOf {
            validarCodigoDescuento(codigoAplicadoActual)
        }
    }

    // calculamos cuanto dinero se resta si hay un descuento del 10 por ciento
    val importeDescuento by remember {
        derivedStateOf {
            if (descuentoAplicado) subTotal * 0.10 else 0.0
        }
    }

    // subtotal despues de quitarle el dinero del descuento
    val subtotalConDescuento by remember {
        derivedStateOf {
            subTotal - importeDescuento
        }
    }

    // calculamos el iva del 21 por ciento sobre el precio con descuento
    val iva by remember {
        derivedStateOf {
            subtotalConDescuento * 0.21
        }
    }

    // comprobamos si el envio es gratis cuando el total con iva supera los 100 euros
    val envioGratuito by remember {
        derivedStateOf {
            (subtotalConDescuento + iva) >= 100.0
        }
    }

    // establecemos el coste del envio segun si es gratis o no
    val costeEnvio by remember {
        derivedStateOf {
            if (subTotal == 0.0) 0.0 
            else if (envioGratuito) 0.0 else 5.99
        }
    }

    // sumamos todo para tener el precio final que pagara el usuario
    val total by remember {
        derivedStateOf {
            if (subTotal == 0.0) 0.0
            else subtotalConDescuento + iva + costeEnvio
        }
    }

    // contamos cuantos productos hay en total en el carrito
    val numeroTotalArticulosCarrito by remember {
        derivedStateOf {
            listaCarritoCompra.sumOf { it.cantidad }
        }
    }

    // calculamos el ahorro total sumando el descuento y el envio si es gratis
    val ahorroTotalCliente by remember {
        derivedStateOf {
            importeDescuento + if (envioGratuito && subTotal > 0) 5.99 else 0.0
        }
    }

    // funcion para añadir un producto al carrito o subir la cantidad si ya existe
    fun agregarProducto(producto: Producto) {
        val index = listaCarritoCompra.indexOfFirst { it.producto.id == producto.id }
        if (index != -1) {
            val item = listaCarritoCompra[index]
            listaCarritoCompra[index] = item.copy(cantidad = item.cantidad + 1)
        } else {
            listaCarritoCompra.add(ItemCarrito(producto, 1))
        }
    }

    // funcion para cambiar la cantidad de un item o borrarlo si llega a cero
    fun modificarCantidad(itemCarrito: ItemCarrito, incremento: Int) {
        val index = listaCarritoCompra.indexOf(itemCarrito)
        if (index != -1) {
            val nuevaCantidad = itemCarrito.cantidad + incremento
            if (nuevaCantidad <= 0) {
                listaCarritoCompra.removeAt(index)
            } else {
                listaCarritoCompra[index] = itemCarrito.copy(cantidad = nuevaCantidad)
            }
        }
    }

    // estado para controlar el desplazamiento vertical de toda la pantalla
    val scrollStatePrincipal = rememberScrollState()

    // columna principal que permite scroll y tiene separacion entre elementos
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollStatePrincipal)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // titulo de la aplicacion
        Text(
            text = "🛒 carrito de compra",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        // tarjeta con el resumen rapido de articulos y precio actual
        Card(
            colors = CardDefaults.cardColors(containerColor = purpleLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("$numeroTotalArticulosCarrito articulos", fontWeight = FontWeight.SemiBold)
                Column(horizontalAlignment = Alignment.End) {
                    Text(String.format("%.2f€", total), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    if (ahorroTotalCliente > 0) {
                        Text("ahorro: ${String.format("%.2f€", ahorroTotalCliente)}", color = greenText, fontSize = 12.sp)
                    }
                }
            }
        }

        // subtitulo de productos disponibles
        Text("productos disponibles", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        // contenedor con altura fija para la lista de productos con su propio scroll
        Box(modifier = Modifier.height(280.dp)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // mostramos cada producto del catalogo
                items(listaProductosDisponibles) { producto ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(producto.nombre, fontWeight = FontWeight.Medium)
                                Text("${producto.precioUnitario}€", color = Color.Gray, fontSize = 14.sp)
                            }
                            // boton para añadir el producto al carrito
                            IconButton(onClick = { agregarProducto(producto) }) {
                                Icon(Icons.Default.Add, contentDescription = "añadir")
                            }
                        }
                    }
                }
            }
        }

        // subtitulo de la seccion del carrito
        Text(
            "tu carrito ($numeroTotalArticulosCarrito articulos)",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        // mensaje si no hay nada en el carrito
        if (listaCarritoCompra.isEmpty()) {
            Text("el carrito esta vacio", modifier = Modifier.padding(8.dp), color = Color.Gray)
        } else {
            // recorremos cada item que hay en el carrito
            listaCarritoCompra.forEach { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = purpleLight)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.producto.nombre, fontWeight = FontWeight.Medium)
                            Text(
                                "${item.producto.precioUnitario}€ x ${item.cantidad}",
                                color = Color.Gray,
                                fontSize = 14.sp
                            )
                        }
                        // botones para controlar la cantidad del producto
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // boton para quitar una unidad
                            IconButton(onClick = { modificarCantidad(item, -1) }) {
                                Icon(Icons.Default.Clear, contentDescription = "disminuir")
                            }
                            Text("${item.cantidad}", fontWeight = FontWeight.Bold)
                            // boton para añadir una unidad
                            IconButton(onClick = { modificarCantidad(item, 1) }) {
                                Icon(Icons.Default.Add, contentDescription = "aumentar")
                            }
                            // boton para borrar el producto entero
                            IconButton(onClick = { modificarCantidad(item, -item.cantidad) }) {
                                Icon(Icons.Default.Delete, contentDescription = "eliminar", tint = Color.Red)
                            }
                        }
                    }
                }
            }
        }

        // seccion para introducir el codigo promocional
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("codigo de descuento", fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // campo de entrada de texto para el codigo
                OutlinedTextField(
                    value = codigoInput,
                    onValueChange = { codigoInput = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("codigo") },
                    singleLine = true
                )
                // boton para aplicar el codigo escrito
                Button(
                    onClick = { codigoAplicadoActual = codigoInput },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("aplicar", color = Color.Black)
                }
            }
            // aviso si el descuento se ha aplicado bien
            if (descuentoAplicado) {
                Text("¡codigo aplicado con exito!", color = greenText, fontSize = 12.sp)
            }
        }

        // tarjeta final con todos los calculos de la compra
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = pinkLight)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("resumen de compra", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                
                // linea del subtotal
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("subtotal")
                    Text(String.format("%.2f€", subTotal))
                }
                
                // linea del descuento si existe
                if (descuentoAplicado) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("descuento (10%)", color = greenText)
                        Text("-${String.format("%.2f€", importeDescuento)}", color = greenText)
                    }
                }
                
                // linea del iva
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("iva (21%)")
                    Text(String.format("%.2f€", iva))
                }
                
                // linea del envio que cambia a gratis si se cumple la condicion
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("envio")
                    if (envioGratuito && subTotal > 0) {
                        Text("GRATIS", color = greenText, fontWeight = FontWeight.Bold)
                    } else {
                        Text(String.format("%.2f€", costeEnvio))
                    }
                }
                
                // linea separadora
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                
                // linea del total final en grande
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("TOTAL", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    Text(
                        String.format("%.2f€", total),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = Color(0xFF3F51B5)
                    )
                }
            }
        }
    }
}

// funcion externa para comprobar si el codigo de descuento es uno de los validos
fun validarCodigoDescuento(codigo: String): Boolean {
    val codigosValidos = listOf("DESCUENTO10", "PROMO2024")
    return codigosValidos.contains(codigo.uppercase())
}
