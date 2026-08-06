import 'package:flutter/material.dart';

import '../../../core/theme/app_tokens.dart';
import '../../../core/widgets/skeleton_block.dart';

class ProductsSkeleton extends StatelessWidget {
  const ProductsSkeleton({super.key});

  @override
  Widget build(BuildContext context) {
    return ListView(
      physics: const AlwaysScrollableScrollPhysics(),
      padding: const EdgeInsets.all(AppSpacing.lg),
      children: const [
        Row(
          children: [
            Expanded(child: SkeletonBlock(height: 100)),
            SizedBox(width: AppSpacing.md),
            Expanded(child: SkeletonBlock(height: 100)),
          ],
        ),
        SizedBox(height: AppSpacing.xl),
        SkeletonBlock(width: 120, height: 20),
        SizedBox(height: AppSpacing.md),
        Row(
          children: [
            Expanded(child: SkeletonBlock(height: 180)),
            SizedBox(width: AppSpacing.md),
            Expanded(child: SkeletonBlock(height: 180)),
          ],
        ),
        SizedBox(height: AppSpacing.md),
        Row(
          children: [
            Expanded(child: SkeletonBlock(height: 180)),
            SizedBox(width: AppSpacing.md),
            Expanded(child: SkeletonBlock(height: 180)),
          ],
        ),
      ],
    );
  }
}
