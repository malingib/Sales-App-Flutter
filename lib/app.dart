import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';

import 'core/router/app_router.dart';
import 'core/theme/app_theme.dart';

class MobiWaveSalesApp extends StatelessWidget {
  final GoRouter? router;

  const MobiWaveSalesApp({super.key, this.router});

  @override
  Widget build(BuildContext context) {
    return MaterialApp.router(
      title: 'MobiWave Sales OS',
      debugShowCheckedModeBanner: false,
      theme: buildAppTheme(),
      routerConfig: router ?? AppRouter.router,
    );
  }
}
