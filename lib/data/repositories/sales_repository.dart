import 'package:flutter/material.dart';

import '../../core/theme/app_tokens.dart';
import '../models/sale.dart';
import '../models/summary.dart';

class SalesRepository {
  Future<SalesSummary> fetchSummary() async {
    await Future<void>.delayed(const Duration(milliseconds: 600));
    return const SalesSummary(
      monthToDate: 4800,
      monthChangePct: 8.5,
      commissions: 86,
      avgSale: 640,
    );
  }

  Future<List<Sale>> fetchTodaysTransactions() async {
    await Future<void>.delayed(const Duration(milliseconds: 600));
    return const [
      Sale(
        id: 's1',
        product: 'iPhone 15 Pro',
        customer: 'Ahmed Distribution',
        time: '10:24 AM',
        amount: 899,
        icon: Icons.phone_iphone,
        iconColor: AppColors.navyTeal,
      ),
      Sale(
        id: 's2',
        product: 'Galaxy S24 Ultra',
        customer: 'City Phones',
        time: '09:15 AM',
        amount: 1199,
        icon: Icons.phone_android,
        iconColor: AppColors.navyTealLight,
      ),
      Sale(
        id: 's3',
        product: 'Buds Pro 2',
        customer: 'TechMax Retail',
        time: '08:02 AM',
        amount: 129,
        icon: Icons.headphones,
        iconColor: AppColors.amber,
      ),
    ];
  }
}
