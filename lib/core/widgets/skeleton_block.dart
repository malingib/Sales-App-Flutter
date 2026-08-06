import 'package:flutter/material.dart';

import '../theme/app_tokens.dart';

class SkeletonBlock extends StatelessWidget {
  final double? width;
  final double height;

  const SkeletonBlock({super.key, this.width, required this.height});

  @override
  Widget build(BuildContext context) {
    return Container(
      width: width,
      height: height,
      decoration: BoxDecoration(
        color: AppColors.borderLight.withValues(alpha: 0.6),
        borderRadius: BorderRadius.circular(AppRadius.sm),
      ),
    );
  }
}
