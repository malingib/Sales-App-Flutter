import 'package:flutter/material.dart';

class Product {
  final String id;
  final String name;
  final double price;
  final int stock;
  final IconData icon;
  final bool lowStock;

  const Product({
    required this.id,
    required this.name,
    required this.price,
    required this.stock,
    required this.icon,
    this.lowStock = false,
  });
}
