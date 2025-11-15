import 'package:flutter/foundation.dart';
import 'package:m_hike_flutter/helpers/database_helper.dart';
import 'package:m_hike_flutter/helpers/image_helper.dart';
import 'package:m_hike_flutter/models/observation.dart';

class ObservationViewModel extends ChangeNotifier {
  List<Observation> _observations = [];
  bool _isLoading = false;

  List<Observation> get observations => _observations;
  bool get isLoading => _isLoading;

  final DatabaseHelper _dbHelper = DatabaseHelper();

  Future<void> loadObservations(int hikeId) async {
    _isLoading = true;
    notifyListeners();
    _observations = await _dbHelper.getObservationsForHike(hikeId);
    _isLoading = false;
    notifyListeners();
  }

  Future<bool> addObservation(Observation observation) async {
    final id = await _dbHelper.insertObservation(observation);
    if (id > 0) {
      loadObservations(observation.hikeId);
      return true;
    }
    return false;
  }

  Future<bool> updateObservation(Observation observation) async {
    final rowsAffected = await _dbHelper.updateObservation(observation);
    if (rowsAffected > 0) {
      loadObservations(observation.hikeId);
      return true;
    }
    return false;
  }

  Future<void> deleteObservation(Observation observation) async {
    await ImageHelper.deleteImage(observation.imagePath);
    await _dbHelper.deleteObservation(observation.id!);
    loadObservations(observation.hikeId);
  }
}
