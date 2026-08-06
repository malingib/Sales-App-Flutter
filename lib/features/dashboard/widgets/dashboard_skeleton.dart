import 'package:flutter/material.dart';

import '../../../core/theme/app_tokens.dart';
import '../../../core/widgets/skeleton_block.dart';

class DashboardSkeleton extends StatelessWidget {
  const DashboardSkeleton({super.key});

  @override
  Widget build(BuildContext context) {
    return ListView(
      physics: const AlwaysScrollableScrollPhysics(),
      padding: const EdgeInsets.all(AppSpacing.lg),
      children: const [
        SkeletonBlock(width: 80, height: 20),
        SizedBox(height: AppSpacing.md),
        SkeletonBlock(height: 120),
        SizedBox(height: AppSpacing.md),
        Row(
          children: [
            Expanded(child: SkeletonBlock(height: 100)),
            SizedBox(width: AppSpacing.md),
            Expanded(child: SkeletonBlock(height: 100)),
          ],
        ),
        SizedBox(height: AppSpacing.xl),
        SkeletonBlock(width: 160, height: 20),
        SizedBox(height: AppSpacing.md),
        SkeletonBlock(height: 64),
        SizedBox(height: AppSpacing.xl),
        SkeletonBlock(width: 140, height: 20),
        SizedBox(height: AppSpacing.md),
        SkeletonBlock(height: 64),
      ],
    );
  }
}
