import 'package:flutter/material.dart';

/// Shows an honest "coming soon" SnackBar for not-yet-implemented flows.
void showComingSoon(BuildContext context, String feature) {
  ScaffoldMessenger.of(context).showSnackBar(
    SnackBar(content: Text('$feature — coming soon')),
  );
}
