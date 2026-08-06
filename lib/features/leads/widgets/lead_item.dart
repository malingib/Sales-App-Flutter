import 'package:flutter/material.dart';

import '../../../core/theme/app_tokens.dart';
import '../../../core/widgets/coming_soon.dart';
import '../../../core/widgets/status_badge.dart';
import '../../../data/models/lead.dart';

class LeadItem extends StatelessWidget {
  final Lead lead;

  const LeadItem({super.key, required this.lead});

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return ListTile(
      leading: CircleAvatar(
        radius: 20,
        backgroundColor: lead.color.withValues(alpha: 0.1),
        child: Text(
          lead.name.split(' ').map((w) => w[0]).take(2).join(),
          style: TextStyle(
            fontSize: 13,
            fontWeight: FontWeight.w600,
            color: lead.color,
          ),
        ),
      ),
      title: Text(
        lead.name,
        style: theme.textTheme.bodyMedium?.copyWith(fontWeight: FontWeight.w600),
      ),
      subtitle: Text(lead.detail, style: theme.textTheme.bodySmall?.copyWith(color: AppColors.slate)),
      trailing: StatusBadge(label: lead.status.label, color: lead.color),
      onTap: () => showComingSoon(context, 'Lead details'),
    );
  }
}
