import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';

import 'package:sales_app_flutter/app.dart';
import 'package:sales_app_flutter/core/router/app_router.dart';

void main() {
  Future<void> pumpApp(WidgetTester tester) async {
    await tester.pumpWidget(
      ProviderScope(child: MobiWaveSalesApp(router: AppRouter.buildRouter())),
    );
    await tester.pump(const Duration(milliseconds: 800));
    await tester.pump();
  }

  Future<void> openTab(WidgetTester tester, String tab) async {
    await tester.tap(find.text(tab));
    await tester.pump();
    await tester.pump(const Duration(milliseconds: 800));
    await tester.pump();
  }

  testWidgets('App boots and shows dashboard', (WidgetTester tester) async {
    await pumpApp(tester);

    expect(find.byType(NavigationBar), findsOneWidget);
    expect(find.text("TODAY'S REVENUE"), findsOneWidget);
  });

  testWidgets('Bottom navigation switches screens', (WidgetTester tester) async {
    await pumpApp(tester);

    await openTab(tester, 'Sales');

    expect(find.text('MONTH TO DATE'), findsOneWidget);

    await tester.scrollUntilVisible(find.text('New Sale'), 100);
    expect(find.text('New Sale'), findsOneWidget);
  });

  testWidgets('Leads screen shows pipeline and filters', (WidgetTester tester) async {
    await pumpApp(tester);

    await openTab(tester, 'Leads');

    expect(find.text('Lead Pipeline'), findsOneWidget);
    expect(find.text('All'), findsOneWidget);
    expect(find.text('Sarah Kim'), findsOneWidget);
  });

  testWidgets('Lead filter narrows the list', (WidgetTester tester) async {
    await pumpApp(tester);

    await openTab(tester, 'Leads');

    final coldChip = find.descendant(
      of: find.byType(SingleChildScrollView),
      matching: find.text('COLD'),
    );
    await tester.tap(coldChip);
    await tester.pump();

    expect(find.text('James Wilson'), findsOneWidget);
    expect(find.text('Sarah Kim'), findsNothing);
  });

  testWidgets('Products screen shows catalog', (WidgetTester tester) async {
    await pumpApp(tester);

    await openTab(tester, 'Products');

    expect(find.text('Catalog'), findsOneWidget);
    expect(find.text('iPhone 15 Pro'), findsOneWidget);
    expect(find.text('Galaxy S24'), findsOneWidget);
  });

  testWidgets('More screen shows account sections', (WidgetTester tester) async {
    await pumpApp(tester);

    await openTab(tester, 'More');

    expect(find.text('Account'), findsOneWidget);
    expect(find.text('Field Rep'), findsOneWidget);
    expect(find.text('Launch Native App'), findsOneWidget);
  });

  testWidgets('New sale sheet opens and records', (WidgetTester tester) async {
    await pumpApp(tester);

    await openTab(tester, 'Sales');

    await tester.scrollUntilVisible(find.text('New Sale'), 100);
    await tester.tap(find.text('New Sale'));
    await tester.pumpAndSettle();

    expect(find.text('CUSTOMER'), findsOneWidget);
    expect(find.text('Record Sale'), findsOneWidget);

    await tester.tap(find.text('Record Sale'));
    await tester.pump();

    expect(find.text('Sale recorded'), findsOneWidget);
  });
}
