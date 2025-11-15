import 'dart:io';
import 'package:flutter/material.dart';
import 'package:m_hike_flutter/helpers/database_helper.dart';
import 'package:m_hike_flutter/models/hike.dart';
import 'package:m_hike_flutter/models/observation.dart';
import 'package:m_hike_flutter/screens/add_edit_observation_screen.dart';
import 'package:m_hike_flutter/viewmodels/observation_viewmodel.dart';
import 'package:provider/provider.dart';

class HikeDetailScreen extends StatefulWidget {
  final int hikeId;
  const HikeDetailScreen({super.key, required this.hikeId});

  @override
  State<HikeDetailScreen> createState() => _HikeDetailScreenState();
}

class _HikeDetailScreenState extends State<HikeDetailScreen> {
  Hike? _hike;
  bool _isLoadingHike = true;

  @override
  void initState() {
    super.initState();
    _loadHikeDetails();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      context.read<ObservationViewModel>().loadObservations(widget.hikeId);
    });
  }

  Future<void> _loadHikeDetails() async {
    setState(() {
      _isLoadingHike = true;
    });
    _hike = await DatabaseHelper().getHikeById(widget.hikeId);
    setState(() {
      _isLoadingHike = false;
    });
  }

  @override
  Widget build(BuildContext context) {
    if (_isLoadingHike) {
      return Scaffold(
        appBar: AppBar(),
        body: const Center(child: CircularProgressIndicator()),
      );
    }

    if (_hike == null) {
      return Scaffold(
        appBar: AppBar(),
        body: const Center(child: Text('Hike not found.')),
      );
    }

    return Scaffold(
      appBar: AppBar(title: Text(_hike!.name)),
      body: NestedScrollView(
        headerSliverBuilder: (context, innerBoxIsScrolled) {
          return [SliverToBoxAdapter(child: _buildHikeDetailsCard(_hike!))];
        },
        body: _buildObservationList(),
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: () {
          Navigator.push(
            context,
            MaterialPageRoute(
              builder: (context) =>
                  AddEditObservationScreen(hikeId: widget.hikeId),
            ),
          );
        },
        child: const Icon(Icons.add_comment),
        tooltip: 'Add Observation',
      ),
    );
  }

  Widget _buildHikeDetailsCard(Hike hike) {
    return Card(
      margin: const EdgeInsets.all(12),
      elevation: 4,
      child: Padding(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            _detailRow(Icons.location_on, 'Location', hike.location),
            _detailRow(Icons.calendar_today, 'Date', hike.date),
            _detailRow(Icons.linear_scale, 'Length', '${hike.length} km'),
            _detailRow(Icons.speed, 'Difficulty', hike.difficulty),
            _detailRow(
              Icons.local_parking,
              'Parking',
              hike.parking ? 'Yes' : 'No',
            ),
            if (hike.terrain != null && hike.terrain!.isNotEmpty)
              _detailRow(Icons.terrain, 'Terrain', hike.terrain!),
            if (hike.weather != null && hike.weather!.isNotEmpty)
              _detailRow(Icons.cloud, 'Weather', hike.weather!),
            if (hike.description != null && hike.description!.isNotEmpty) ...[
              const Divider(height: 24),
              Text(
                'Description:',
                style: Theme.of(context).textTheme.titleSmall,
              ),
              const SizedBox(height: 4),
              Text(hike.description!),
            ],
          ],
        ),
      ),
    );
  }

  Widget _detailRow(IconData icon, String label, String value) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 6.0),
      child: Row(
        children: [
          Icon(icon, size: 20, color: Theme.of(context).colorScheme.primary),
          const SizedBox(width: 12),
          Text('$label: ', style: const TextStyle(fontWeight: FontWeight.bold)),
          Expanded(child: Text(value)),
        ],
      ),
    );
  }

  Widget _buildObservationList() {
    return Consumer<ObservationViewModel>(
      builder: (context, viewModel, child) {
        if (viewModel.isLoading) {
          return const Center(child: CircularProgressIndicator());
        }
        if (viewModel.observations.isEmpty) {
          return const Center(
            child: Padding(
              padding: EdgeInsets.all(16.0),
              child: Text(
                'No observations found for this hike.\nTap + to add one!',
                textAlign: TextAlign.center,
              ),
            ),
          );
        }

        return ListView.builder(
          padding: const EdgeInsets.only(bottom: 80),
          itemCount: viewModel.observations.length,
          itemBuilder: (context, index) {
            final obs = viewModel.observations[index];
            return _buildObservationCard(context, obs);
          },
        );
      },
    );
  }

  Widget _buildObservationCard(BuildContext context, Observation obs) {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
      child: Padding(
        padding: const EdgeInsets.all(12.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            if (obs.imagePath != null && obs.imagePath!.isNotEmpty)
              ClipRRect(
                borderRadius: BorderRadius.circular(8.0),
                child: Image.file(
                  File(obs.imagePath!),
                  width: double.infinity,
                  height: 200,
                  fit: BoxFit.cover,
                  errorBuilder: (context, error, stackTrace) {
                    return Container(
                      height: 100,
                      color: Colors.grey[200],
                      child: const Center(child: Icon(Icons.broken_image)),
                    );
                  },
                ),
              ),
            if (obs.imagePath != null && obs.imagePath!.isNotEmpty)
              const SizedBox(height: 12),

            Text(
              obs.observationText,
              style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w500),
            ),
            const SizedBox(height: 4),
            Text(
              'Time: ${obs.time}',
              style: const TextStyle(fontSize: 12, color: Colors.grey),
            ),
            if (obs.comment != null && obs.comment!.isNotEmpty) ...[
              const SizedBox(height: 8),
              Text(
                'Comment: "${obs.comment}"',
                style: const TextStyle(fontStyle: FontStyle.italic),
              ),
            ],
            const Divider(),
            Row(
              mainAxisAlignment: MainAxisAlignment.end,
              children: [
                IconButton(
                  icon: const Icon(Icons.edit, color: Colors.orange),
                  onPressed: () {
                    Navigator.push(
                      context,
                      MaterialPageRoute(
                        builder: (context) => AddEditObservationScreen(
                          hikeId: obs.hikeId,
                          observation: obs,
                        ),
                      ),
                    );
                  },
                  tooltip: 'Edit Observation',
                ),
                IconButton(
                  icon: const Icon(Icons.delete, color: Colors.red),
                  onPressed: () => _confirmDeleteObs(context, obs),
                  tooltip: 'Delete Observation',
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }

  void _confirmDeleteObs(BuildContext context, Observation obs) {
    showDialog(
      context: context,
      builder: (BuildContext ctx) {
        return AlertDialog(
          title: const Text('Delete Observation?'),
          content: const Text(
            'Are you sure you want to delete this observation?',
          ),
          actions: [
            TextButton(
              child: const Text('Cancel'),
              onPressed: () => Navigator.of(ctx).pop(),
            ),
            TextButton(
              child: const Text('Delete', style: TextStyle(color: Colors.red)),
              onPressed: () {
                context.read<ObservationViewModel>().deleteObservation(obs);
                Navigator.of(ctx).pop();
              },
            ),
          ],
        );
      },
    );
  }
}
