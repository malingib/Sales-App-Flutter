import 'package:flutter/material.dart';

class Sale {
  final String id;
  final String product;
  final String customer;
  final String time;
  final double amount;
  final IconData icon;
  final Color iconColor;

  const Sale({
    required this.id,
    required this.product,
    required this.customer,
    required this.time,
    required this.amount,
    required this.icon,
    required this.iconColor,
  });
}
