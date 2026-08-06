import '../../core/theme/app_tokens.dart';
import '../models/lead.dart';

class LeadsRepository {
  Future<List<Lead>> fetchLeads() async {
    await Future<void>.delayed(const Duration(milliseconds: 600));
    return const [
      Lead(
        id: 'l1',
        name: 'Sarah Kim',
        detail: 'TechMax Retail · 14 devices',
        status: LeadStatus.hot,
        color: AppColors.coral,
      ),
      Lead(
        id: 'l2',
        name: 'David Chen',
        detail: 'City Phones · 8 devices',
        status: LeadStatus.warm,
        color: AppColors.amber,
      ),
      Lead(
        id: 'l3',
        name: 'Maria Rodriguez',
        detail: 'Ahmed Distribution · 22 devices',
        status: LeadStatus.newLead,
        color: AppColors.navyTeal,
      ),
      Lead(
        id: 'l4',
        name: 'James Wilson',
        detail: 'Westside Mobile · 5 devices',
        status: LeadStatus.cold,
        color: AppColors.slate,
      ),
    ];
  }
}
