package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.AppDatabase
import com.example.data.repository.LocalMarketplaceRepository
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.ComparePricesScreen
import com.example.ui.screens.FavouritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MerchantDashboardScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.ShopProfileScreen
import com.example.ui.theme.SakiMartTheme
import com.example.ui.viewmodel.MarketplaceViewModel
import com.example.ui.viewmodel.MarketplaceViewModelFactory

private object Routes {
  const val HOME = "home"
  const val CATEGORIES = "categories"
  const val SEARCH = "search"
  const val CART = "cart"
  const val PROFILE = "profile"
  const val FAVOURITES = "favourites"
  const val ORDERS = "orders"
  const val CHECKOUT = "checkout"
  const val MERCHANT = "merchant"
  const val ADMIN = "admin"
  const val PRODUCT = "product/{productId}"
  const val COMPARE = "compare/{productId}"
  const val SHOP = "shop/{shopId}"

  fun product(id: String) = "product/$id"
  fun compare(id: String) = "compare/$id"
  fun shop(id: String) = "shop/$id"
}

private data class TopNavItem(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val tag: String,
)

private val bottomNavItems = listOf(
  TopNavItem(Routes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
  TopNavItem(Routes.CATEGORIES, "Categories", Icons.Rounded.Category, Icons.Outlined.Category, "nav_categories"),
  TopNavItem(Routes.SEARCH, "Search", Icons.Rounded.Search, Icons.Outlined.Search, "nav_search"),
  TopNavItem(Routes.CART, "Cart", Icons.Rounded.ShoppingCart, Icons.Outlined.ShoppingCart, "nav_cart"),
  TopNavItem(Routes.PROFILE, "Account", Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile"),
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val db = AppDatabase.getInstance(applicationContext)
    val repo = LocalMarketplaceRepository(db.marketplaceDao())

    setContent {
      SakiMartTheme {
        val vm: MarketplaceViewModel = viewModel(factory = MarketplaceViewModelFactory(repo))
        SakiMartApp(viewModel = vm)
      }
    }
  }
}

@Composable
private fun SakiMartApp(viewModel: MarketplaceViewModel) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val navController = rememberNavController()
  val snackbarHostState = remember { SnackbarHostState() }
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route

  LaunchedEffect(Unit) {
    viewModel.messages.collect { msg ->
      snackbarHostState.showSnackbar(msg)
    }
  }

  val showTopLevelNav = currentRoute in bottomNavItems.map { it.route }

  fun navigateTopLevel(route: String) {
    navController.navigate(route) {
      popUpTo(Routes.HOME) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp && showTopLevelNav

    Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      bottomBar = {
        if (showTopLevelNav && !useRail) {
          NavigationBar(
            windowInsets = WindowInsets.navigationBars,
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            bottomNavItems.forEach { item ->
              val selected = currentRoute == item.route
              NavigationBarItem(
                selected = selected,
                onClick = { navigateTopLevel(item.route) },
                icon = {
                  val icon = if (selected) item.selectedIcon else item.unselectedIcon
                  if (item.route == Routes.CART && state.cartItemCount > 0) {
                    BadgedBox(badge = { Badge { Text("${state.cartItemCount}") } }) {
                      Icon(icon, contentDescription = item.label)
                    }
                  } else {
                    Icon(icon, contentDescription = item.label)
                  }
                },
                label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.testTag(item.tag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      if (state.isLoading) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator()
        }
      } else {
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          if (useRail) {
            NavigationRail(
              containerColor = MaterialTheme.colorScheme.surface,
              modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
            ) {
              bottomNavItems.forEach { item ->
                val selected = currentRoute == item.route
                NavigationRailItem(
                  selected = selected,
                  onClick = { navigateTopLevel(item.route) },
                  icon = {
                    val icon = if (selected) item.selectedIcon else item.unselectedIcon
                    if (item.route == Routes.CART && state.cartItemCount > 0) {
                      BadgedBox(badge = { Badge { Text("${state.cartItemCount}") } }) {
                        Icon(icon, contentDescription = item.label)
                      }
                    } else {
                      Icon(icon, contentDescription = item.label)
                    }
                  },
                  label = { Text(item.label) },
                )
              }
            }
          }

          NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.weight(1f),
          ) {
            composable(Routes.HOME) {
              HomeScreen(
                state = state,
                onSelectLocation = viewModel::selectLocation,
                onDismissDemoBanner = viewModel::dismissDemoBanner,
                onOpenSearch = { initialQuery ->
                  if (initialQuery.isNotBlank()) viewModel.updateQuery(initialQuery)
                  navigateTopLevel(Routes.SEARCH)
                },
                onOpenCategory = { catId ->
                  viewModel.openCategoryInSearch(catId)
                  navigateTopLevel(Routes.SEARCH)
                },
                onOpenAllCategories = { navigateTopLevel(Routes.CATEGORIES) },
                onOpenProduct = { id -> navController.navigate(Routes.product(id)) },
                onCompareProduct = { id -> navController.navigate(Routes.compare(id)) },
                onOpenShop = { id -> navController.navigate(Routes.shop(id)) },
                onToggleFavourite = viewModel::toggleFavourite,
                onAddToCart = { ep -> viewModel.addToCart(ep.product) },
              )
            }

            composable(Routes.CATEGORIES) {
              CategoriesScreen(
                state = state,
                onSelectCategory = { catId ->
                  viewModel.openCategoryInSearch(catId)
                  navigateTopLevel(Routes.SEARCH)
                },
              )
            }

            composable(Routes.SEARCH) {
              SearchScreen(
                state = state,
                onQueryChange = viewModel::updateQuery,
                onFiltersChange = viewModel::updateFilters,
                onResetFilters = viewModel::resetFilters,
                onOpenProduct = { id -> navController.navigate(Routes.product(id)) },
                onCompareProduct = { id -> navController.navigate(Routes.compare(id)) },
                onToggleFavourite = viewModel::toggleFavourite,
                onAddToCart = { ep -> viewModel.addToCart(ep.product) },
              )
            }

            composable(Routes.CART) {
              CartScreen(
                state = state,
                onSetQty = viewModel::setCartQty,
                onRemove = viewModel::removeFromCart,
                onProceedToCheckout = { navController.navigate(Routes.CHECKOUT) },
                onExplore = { navigateTopLevel(Routes.HOME) },
                onOpenProduct = { id -> navController.navigate(Routes.product(id)) },
              )
            }

            composable(Routes.PROFILE) {
              ProfileScreen(
                state = state,
                onSaveProfile = viewModel::updateProfile,
                onSwitchRole = viewModel::switchRole,
                onOpenFavourites = { navController.navigate(Routes.FAVOURITES) },
                onOpenOrders = { navController.navigate(Routes.ORDERS) },
                onOpenMerchantDashboard = { navController.navigate(Routes.MERCHANT) },
                onOpenAdminDashboard = { navController.navigate(Routes.ADMIN) },
                onResetDemoData = viewModel::resetDemoData,
              )
            }

            composable(Routes.FAVOURITES) {
              FavouritesScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onOpenProduct = { id -> navController.navigate(Routes.product(id)) },
                onCompareProduct = { id -> navController.navigate(Routes.compare(id)) },
                onToggleFavourite = viewModel::toggleFavourite,
                onAddToCart = { ep -> viewModel.addToCart(ep.product) },
                onBrowseHome = { navigateTopLevel(Routes.HOME) },
              )
            }

            composable(Routes.ORDERS) {
              OrdersScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onSubmitReview = viewModel::submitReview,
                onOpenShop = { id -> navController.navigate(Routes.shop(id)) },
                onExplore = { navigateTopLevel(Routes.HOME) },
              )
            }

            composable(Routes.CHECKOUT) {
              CheckoutScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onSubmitOrder = { name, phone, area, landmark, delivery, payment, note ->
                  viewModel.submitCheckout(
                    customerName = name,
                    customerPhone = phone,
                    neighbourhood = area,
                    landmark = landmark,
                    deliveryOption = delivery,
                    paymentMethod = payment,
                    note = note,
                    onSuccess = {
                      navController.navigate(Routes.ORDERS) {
                        popUpTo(Routes.HOME)
                      }
                    },
                  )
                },
              )
            }

            composable(
              route = Routes.PRODUCT,
              arguments = listOf(navArgument("productId") { type = NavType.StringType }),
            ) { entry ->
              val id = entry.arguments?.getString("productId").orEmpty()
              ProductDetailScreen(
                productId = id,
                state = state,
                onBack = { navController.popBackStack() },
                onOpenShop = { shopId -> navController.navigate(Routes.shop(shopId)) },
                onCompare = { prodId -> navController.navigate(Routes.compare(prodId)) },
                onToggleFavourite = viewModel::toggleFavourite,
                onAddToCart = { ep -> viewModel.addToCart(ep.product) },
                onSubmitReport = viewModel::submitReport,
              )
            }

            composable(
              route = Routes.COMPARE,
              arguments = listOf(navArgument("productId") { type = NavType.StringType }),
            ) { entry ->
              val id = entry.arguments?.getString("productId").orEmpty()
              ComparePricesScreen(
                productId = id,
                state = state,
                onBack = { navController.popBackStack() },
                onOpenProduct = { prodId -> navController.navigate(Routes.product(prodId)) },
                onOpenShop = { shopId -> navController.navigate(Routes.shop(shopId)) },
                onAddToCart = { ep -> viewModel.addToCart(ep.product) },
              )
            }

            composable(
              route = Routes.SHOP,
              arguments = listOf(navArgument("shopId") { type = NavType.StringType }),
            ) { entry ->
              val id = entry.arguments?.getString("shopId").orEmpty()
              ShopProfileScreen(
                shopId = id,
                state = state,
                onBack = { navController.popBackStack() },
                onOpenProduct = { prodId -> navController.navigate(Routes.product(prodId)) },
                onCompareProduct = { prodId -> navController.navigate(Routes.compare(prodId)) },
                onToggleFavourite = viewModel::toggleFavourite,
                onAddToCart = { ep -> viewModel.addToCart(ep.product) },
                onSubmitReport = viewModel::submitReport,
              )
            }

            composable(Routes.MERCHANT) {
              MerchantDashboardScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onSwitchShop = viewModel::switchActiveMerchantShop,
                onSaveShop = viewModel::saveMerchantShop,
                onRegisterShop = viewModel::registerNewShop,
                onSaveProduct = viewModel::saveProduct,
                onDeleteProduct = viewModel::deleteProduct,
                onUpdateOrderStatus = viewModel::updateOrderStatus,
              )
            }

            composable(Routes.ADMIN) {
              AdminDashboardScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onApproveShop = viewModel::approveShop,
                onSuspendShop = viewModel::suspendShop,
                onToggleProductHidden = viewModel::toggleProductHidden,
                onUpdateReportStatus = viewModel::updateReportStatus,
                onToggleCategory = viewModel::toggleCategory,
                onSaveSettings = viewModel::saveSettings,
              )
            }
          }
        }
      }
    }
  }
}
