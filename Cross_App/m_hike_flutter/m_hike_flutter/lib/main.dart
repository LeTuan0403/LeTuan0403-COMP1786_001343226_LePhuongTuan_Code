import 'package:flutter/material.dart';
import 'package:m_hike_flutter/screens/hike_list_screen.dart';
import 'package:m_hike_flutter/viewmodels/hike_viewmodel.dart';
import 'package:m_hike_flutter/viewmodels/observation_viewmodel.dart';
import 'package:provider/provider.dart';

void main() {
  WidgetsFlutterBinding.ensureInitialized();

  runApp(const MHikeApp());
}

class MHikeApp extends StatelessWidget {
  const MHikeApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MultiProvider(
      providers: [
        ChangeNotifierProvider(create: (_) => HikeViewModel()),
        ChangeNotifierProvider(create: (_) => ObservationViewModel()),
      ],
      child: MaterialApp(
        title: 'M-Hike',
        theme: ThemeData(
          primarySwatch: Colors.teal,
          visualDensity: VisualDensity.adaptivePlatformDensity,
          useMaterial3: true,
          colorScheme: ColorScheme.fromSeed(seedColor: Colors.teal),
        ),
        debugShowCheckedModeBanner: false,
        home: HikeListScreen(),
      ),
    );
  }
}
