import 'package:flutter/material.dart';

import '../../../core/theme/app_tokens.dart';
import '../../../core/widgets/app_form_field.dart';
import '../../../core/widgets/skeleton_block.dart';

class LeadsSkeleton extends StatelessWidget {
  const LeadsSkeleton({super.key});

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
        SkeletonBlock(width: 140, height: 20),
        SizedBox(height: AppSpacing.md),
        SkeletonBlock(height: 36, width: 300),
        SizedBox(height: AppSpacing.lg),
        SkeletonBlock(height: 260),
      ],
    );
  }
}

class NewLeadSheet extends StatefulWidget {
  const NewLeadSheet({super.key});

  @override
  State<NewLeadSheet> createState() => _NewLeadSheetState();
}

class _NewLeadSheetState extends State<NewLeadSheet> {
  final _nameController = TextEditingController();
  final _companyController = TextEditingController();
  final _devicesController = TextEditingController();

  @override
  void dispose() {
    _nameController.dispose();
    _companyController.dispose();
    _devicesController.dispose();
    super.dispose();
  }

  void _submit() {
    Navigator.of(context).pop();
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(content: Text('Lead added')),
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
                'Add Lead',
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
            label: 'Name',
            controller: _nameController,
            hint: 'e.g. Sarah Kim',
          ),
          const SizedBox(height: AppSpacing.md),
          AppFormField(
            label: 'Company',
            controller: _companyController,
            hint: 'e.g. TechMax Retail',
          ),
          const SizedBox(height: AppSpacing.md),
          AppFormField(
            label: 'Devices',
            controller: _devicesController,
            hint: 'e.g. 14',
            keyboardType: TextInputType.number,
          ),
          const SizedBox(height: AppSpacing.xl),
          PrimaryButton(
            onPressed: _submit,
            icon: Icons.check,
            label: 'Add Lead',
          ),
        ],
      ),
    );
  }
}
