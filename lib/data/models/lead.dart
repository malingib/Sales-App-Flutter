import 'package:flutter/material.dart';

enum LeadStatus {
  hot,
  warm,
  newLead,
  cold;

  String get label {
    switch (this) {
      case LeadStatus.hot:
        return 'HOT';
      case LeadStatus.warm:
        return 'WARM';
      case LeadStatus.newLead:
        return 'NEW';
      case LeadStatus.cold:
        return 'COLD';
    }
  }
}

class Lead {
  final String id;
  final String name;
  final String detail;
  final LeadStatus status;
  final Color color;

  const Lead({
    required this.id,
    required this.name,
    required this.detail,
    required this.status,
    required this.color,
  });
}
