class Observation {
  int? id;
  int hikeId;
  String observationText;
  String time;
  String? comment;
  String? imagePath;

  Observation({
    this.id,
    required this.hikeId,
    required this.observationText,
    required this.time,
    this.comment,
    this.imagePath,
  });

  factory Observation.fromMap(Map<String, dynamic> map) {
    return Observation(
      id: map['id'],
      hikeId: map['hikeId'],
      observationText: map['observationText'],
      time: map['time'],
      comment: map['comment'],
      imagePath: map['imagePath'],
    );
  }

  Map<String, dynamic> toMap() {
    return {
      'id': id,
      'hikeId': hikeId,
      'observationText': observationText,
      'time': time,
      'comment': comment,
      'imagePath': imagePath,
    };
  }
}
