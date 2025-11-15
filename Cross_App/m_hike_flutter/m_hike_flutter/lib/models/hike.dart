class Hike {
  int? id;
  String name;
  String location;
  String date;
  bool parking;
  String length;
  String difficulty;
  String? description;
  String? terrain;
  String? weather;

  Hike({
    this.id,
    required this.name,
    required this.location,
    required this.date,
    required this.parking,
    required this.length,
    required this.difficulty,
    this.description,
    this.terrain,
    this.weather,
  });

  factory Hike.fromMap(Map<String, dynamic> map) {
    return Hike(
      id: map['id'],
      name: map['name'],
      location: map['location'],
      date: map['date'],
      parking: map['parking'] == 1,
      length: map['length'],
      difficulty: map['difficulty'],
      description: map['description'],
      terrain: map['terrain'],
      weather: map['weather'],
    );
  }

  Map<String, dynamic> toMap() {
    return {
      'id': id,
      'name': name,
      'location': location,
      'date': date,
      'parking': parking ? 1 : 0,
      'length': length,
      'difficulty': difficulty,
      'description': description,
      'terrain': terrain,
      'weather': weather,
    };
  }
}
