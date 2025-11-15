import 'package:flutter/foundation.dart';
import 'package:m_hike_flutter/helpers/database_helper.dart';
import 'package:m_hike_flutter/models/hike.dart';

class HikeViewModel extends ChangeNotifier {
  List<Hike> _hikes = [];
  bool _isLoading = false;
  String _keyword = '';
  SortType _sortType = SortType.dateNewest;

  List<Hike> get hikes => _hikes;
  bool get isLoading => _isLoading;
  String get keyword => _keyword;
  SortType get sortType => _sortType;

  final DatabaseHelper _dbHelper = DatabaseHelper();

  HikeViewModel() {
    loadHikes();
  }

  Future<void> loadHikes() async {
    _isLoading = true;
    notifyListeners();
    _hikes = await _dbHelper.getAllHikes(keyword: _keyword, sort: _sortType);
    _isLoading = false;
    notifyListeners();
  }

  Future<bool> addHike(Hike hike) async {
    final id = await _dbHelper.insertHike(hike);
    if (id > 0) {
      loadHikes();
      return true;
    }
    return false;
  }

  Future<bool> updateHike(Hike hike) async {
    final rowsAffected = await _dbHelper.updateHike(hike);
    if (rowsAffected > 0) {
      loadHikes();
      return true;
    }
    return false;
  }

  Future<void> deleteHike(int id) async {
    await _dbHelper.deleteHike(id);
    loadHikes();
  }

  void search(String keyword) {
    _keyword = keyword;
    loadHikes();
  }

  void sort(SortType sortType) {
    _sortType = sortType;
    loadHikes();
  }

  void resetSearchAndSort() {
    _keyword = '';
    _sortType = SortType.dateNewest;
    loadHikes();
  }
}
