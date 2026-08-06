import 'package:flutter/material.dart';

import '../../../core/theme/app_tokens.dart';
import '../../../core/widgets/app_form_field.dart';
import '../../../core/widgets/skeleton_block.dart';

class SalesSkeleton extends StatelessWidget {
  const SalesSkeleton({super.key});

  @override
  Widget build(BuildContext context) {
    return ListView(
      physics: const AlwaysScrollableScrollPhysics(),
      padding: const EdgeInsets.all(AppSpacing.lg),
      children: const [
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
        SkeletonBlock(height: 200),
        SizedBox(height: AppSpacing.lg),
        SkeletonBlock(height: 44),
      ],
    );
  }
}

class NewSaleSheet extends StatefulWidget {
  const NewSaleSheet({super.key});

  @override
  State<NewSaleSheet> createState() => _NewSaleSheetState();
}

class _NewSaleSheetState extends State<NewSaleSheet> {
  final _customerController = TextEditingController();
  final _productController = TextEditingController();
  final _amountController = TextEditingController();

  @override
  void dispose() {
    _customerController.dispose();
    _productController.dispose();
    _amountController.dispose();
    super.dispose();
  }

  void _submit() {
    Navigator.of(context).pop();
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(content: Text('Sale recorded')),
    );
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final bottomInset = MediaQuery.of(context).viewInsets.bottom;
    return Padding(
      padding: EdgeInsets.fromLTRB(
        AppSpacing.lg,
        AppSpacing.lg,
        AppSpacing.lg,
        AppSpacing.lg + bottomInset,
      ),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Text(
                'New Sale',
                style: theme.textTheme.titleLarge?.copyWith(fontWeight: FontWeight.w700),
              ),
              IconButton(
                icon: const Icon(Icons.close),
                tooltip: 'Close',
                onPressed: () => Navigator.of(context).pop(),
              ),
            ],
          ),
          const SizedBox(height: AppSpacing.md),
          AppFormField(
            label: 'Customer',
            controller: _customerController,
            hint: 'e.g. TechMax Retail',
          ),
          const SizedBox(height: AppSpacing.md),
          AppFormField(
            label: 'Product',
            controller: _productController,
            hint: 'e.g. iPhone 15 Pro',
          ),
          const SizedBox(height: AppSpacing.md),
          AppFormField(
            label: 'Amount',
            controller: _amountController,
            hint: '\$0.00',
            keyboardType: TextInputType.number,
          ),
          const SizedBox(height: AppSpacing.xl),
          PrimaryButton(
            onPressed: _submit,
            icon: Icons.check,
            label: 'Record Sale',
          ),
        ],
      ),
    );
  }
}
