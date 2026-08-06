import 'package:go_router/go_router.dart';

import '../../features/dashboard/dashboard_screen.dart';
import '../../features/leads/leads_screen.dart';
import '../../features/more/more_screen.dart';
import '../../features/products/products_screen.dart';
import '../../features/sales/sales_screen.dart';
import '../../features/shell/main_shell.dart';

class AppRouter {
  static final GoRouter _router = buildRouter();

  /// Builds a fresh [GoRouter]. A new instance is created per call so state
  /// does not leak between tests.
  static GoRouter buildRouter() {
    return GoRouter(
      initialLocation: '/dashboard',
      routes: [
        StatefulShellRoute.indexedStack(
          builder: (context, state, navigationShell) {
            return MainShell(navigationShell: navigationShell);
          },
          branches: [
            StatefulShellBranch(
              routes: [
                GoRoute(
                  path: '/dashboard',
                  pageBuilder: (context, state) =>
                      const NoTransitionPage(child: DashboardScreen()),
                ),
              ],
            ),
            StatefulShellBranch(
              routes: [
                GoRoute(
                  path: '/sales',
                  pageBuilder: (context, state) =>
                      const NoTransitionPage(child: SalesScreen()),
                ),
              ],
            ),
            StatefulShellBranch(
              routes: [
                GoRoute(
                  path: '/leads',
                  pageBuilder: (context, state) =>
                      const NoTransitionPage(child: LeadsScreen()),
                ),
              ],
            ),
            StatefulShellBranch(
              routes: [
                GoRoute(
                  path: '/products',
                  pageBuilder: (context, state) =>
                      const NoTransitionPage(child: ProductsScreen()),
                ),
              ],
            ),
            StatefulShellBranch(
              routes: [
                GoRoute(
                  path: '/more',
                  pageBuilder: (context, state) =>
                      const NoTransitionPage(child: MoreScreen()),
                ),
              ],
            ),
          ],
        ),
      ],
    );
  }

  static GoRouter get router => _router;

  static const String dashboard = '/dashboard';
  static const String sales = '/sales';
  static const String leads = '/leads';
  static const String products = '/products';
  static const String more = '/more';
}
