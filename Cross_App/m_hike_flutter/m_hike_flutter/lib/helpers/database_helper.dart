import 'package:sqflite/sqflite.dart';
import 'package:path/path.dart';
import 'package:m_hike_flutter/models/hike.dart';
import 'package:m_hike_flutter/models/observation.dart';

enum SortType { none, nameAsc, nameDesc, dateNewest, dateOldest }

class DatabaseHelper {
  static final DatabaseHelper _instance = DatabaseHelper._internal();
  factory DatabaseHelper() => _instance;
  DatabaseHelper._internal();

  static Database? _database;

  Future<Database> get database async {
    if (_database != null) return _database!;
    _database = await _initDatabase();
    return _database!;
  }

  Future<Database> _initDatabase() async {
    String path = join(await getDatabasesPath(), 'MHikeDB.db');
    return await openDatabase(
      path,
      version: 1,
      onCreate: _onCreate,
      onConfigure: _onConfigure,
    );
  }

  Future _onConfigure(Database db) async {
    await db.execute('PRAGMA foreign_keys = ON');
  }

  Future _onCreate(Database db, int version) async {
    await db.execute('''
    CREATE TABLE hikes (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      name TEXT NOT NULL,
      location TEXT NOT NULL,
      date TEXT NOT NULL,
      parking INTEGER NOT NULL,
      length TEXT NOT NULL,
      difficulty TEXT NOT NULL,
      description TEXT,
      terrain TEXT,
      weather TEXT
    )
    ''');

    await db.execute('''
    CREATE TABLE observations (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      hikeId INTEGER NOT NULL,
      observationText TEXT NOT NULL,
      time TEXT NOT NULL,
      comment TEXT,
      imagePath TEXT,
      FOREIGN KEY (hikeId) REFERENCES hikes (id) ON DELETE CASCADE
    )
    ''');
  }

  Future<int> insertHike(Hike hike) async {
    Database db = await database;
    return await db.insert('hikes', hike.toMap());
  }

  Future<int> updateHike(Hike hike) async {
    Database db = await database;
    return await db.update(
      'hikes',
      hike.toMap(),
      where: 'id = ?',
      whereArgs: [hike.id],
    );
  }

  Future<int> deleteHike(int id) async {
    Database db = await database;
    return await db.delete('hikes', where: 'id = ?', whereArgs: [id]);
  }

  Future<Hike?> getHikeById(int id) async {
    Database db = await database;
    List<Map<String, dynamic>> maps = await db.query(
      'hikes',
      where: 'id = ?',
      whereArgs: [id],
    );
    if (maps.isNotEmpty) {
      return Hike.fromMap(maps.first);
    }
    return null;
  }

  Future<List<Hike>> getAllHikes({
    String keyword = '',
    SortType sort = SortType.none,
  }) async {
    Database db = await database;
    String? orderBy;

    switch (sort) {
      case SortType.nameAsc:
        orderBy = 'name ASC';
        break;
      case SortType.nameDesc:
        orderBy = 'name DESC';
        break;
      case SortType.dateNewest:
        orderBy = 'date DESC';
        break;
      case SortType.dateOldest:
        orderBy = 'date ASC';
        break;
      case SortType.none:
      default:
        orderBy = 'id DESC';
    }

    List<Map<String, dynamic>> maps = await db.query(
      'hikes',
      where: 'name LIKE ?',
      whereArgs: ['%$keyword%'],
      orderBy: orderBy,
    );

    return List.generate(maps.length, (i) {
      return Hike.fromMap(maps[i]);
    });
  }

  Future<int> insertObservation(Observation observation) async {
    Database db = await database;
    return await db.insert('observations', observation.toMap());
  }

  Future<int> updateObservation(Observation observation) async {
    Database db = await database;
    return await db.update(
      'observations',
      observation.toMap(),
      where: 'id = ?',
      whereArgs: [observation.id],
    );
  }

  Future<int> deleteObservation(int id) async {
    Database db = await database;
    return await db.delete('observations', where: 'id = ?', whereArgs: [id]);
  }

  Future<List<Observation>> getObservationsForHike(int hikeId) async {
    Database db = await database;
    List<Map<String, dynamic>> maps = await db.query(
      'observations',
      where: 'hikeId = ?',
      whereArgs: [hikeId],
      orderBy: 'time DESC',
    );

    return List.generate(maps.length, (i) {
      return Observation.fromMap(maps[i]);
    });
  }
}
