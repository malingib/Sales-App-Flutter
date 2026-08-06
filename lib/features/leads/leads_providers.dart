import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../data/models/lead.dart';
import '../../data/repositories/leads_repository.dart';

final leadsRepositoryProvider = Provider<LeadsRepository>((ref) {
  return LeadsRepository();
});

final leadsProvider = FutureProvider<List<Lead>>((ref) {
  return ref.read(leadsRepositoryProvider).fetchLeads();
});
