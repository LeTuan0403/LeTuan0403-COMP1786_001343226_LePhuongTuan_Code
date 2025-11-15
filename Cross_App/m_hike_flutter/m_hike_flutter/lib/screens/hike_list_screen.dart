import 'package:flutter/material.dart';
import 'package:m_hike_flutter/helpers/database_helper.dart';
import 'package:m_hike_flutter/models/hike.dart';
import 'package:m_hike_flutter/screens/add_edit_hike_screen.dart';
import 'package:m_hike_flutter/screens/add_edit_observation_screen.dart';
import 'package:m_hike_flutter/screens/hike_detail_screen.dart';
import 'package:m_hike_flutter/viewmodels/hike_viewmodel.dart';
import 'package:provider/provider.dart';

class HikeListScreen extends StatefulWidget {
  const HikeListScreen({super.key});

  @override
  State<HikeListScreen> createState() => _HikeListScreenState();
}

class _HikeListScreenState extends State<HikeListScreen> {
  final TextEditingController _searchController = TextEditingController();

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      context.read<HikeViewModel>().loadHikes();
    });
  }

  @override
  Widget build(BuildContext c) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('M-Hike'),
        backgroundColor: Theme.of(c).colorScheme.primaryContainer,
        actions: [_buildSortMenu(c)],
      ),
      body: Column(
        children: [
          _buildSearchBar(c),
          Expanded(child: _buildHikeList()),
        ],
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: () {
          Navigator.push(
            c,
            MaterialPageRoute(builder: (context) => const AddEditHikeScreen()),
          );
        },
        child: const Icon(Icons.add),
        tooltip: 'Add New Hike',
      ),
    );
  }

  Widget _buildSearchBar(BuildContext c) {
    return Padding(
      padding: const EdgeInsets.all(8.0),
      child: Row(
        children: [
          Expanded(
            child: TextField(
              controller: _searchController,
              decoration: InputDecoration(
                labelText: 'Search Hikes by Name',
                prefixIcon: const Icon(Icons.search),
                border: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(12),
                ),
              ),
              onChanged: (value) {
                c.read<HikeViewModel>().search(value);
              },
            ),
          ),
          IconButton(
            icon: const Icon(Icons.clear),
            onPressed: () {
              _searchController.clear();
              c.read<HikeViewModel>().resetSearchAndSort();
            },
            tooltip: 'Reset',
          ),
        ],
      ),
    );
  }

  Widget _buildSortMenu(BuildContext c) {
    final currentSort = c.watch<HikeViewModel>().sortType;

    return PopupMenuButton<SortType>(
      icon: const Icon(Icons.sort),
      tooltip: 'Sort Hikes',
      onSelected: (sortType) {
        c.read<HikeViewModel>().sort(sortType);
      },
      itemBuilder: (context) => [
        PopupMenuItem(
          value: SortType.dateNewest,
          child: Text(
            'Date (Newest First)',
            style: currentSort == SortType.dateNewest
                ? const TextStyle(fontWeight: FontWeight.bold)
                : null,
          ),
        ),
        PopupMenuItem(
          value: SortType.dateOldest,
          child: Text(
            'Date (Oldest First)',
            style: currentSort == SortType.dateOldest
                ? const TextStyle(fontWeight: FontWeight.bold)
                : null,
          ),
        ),
        PopupMenuItem(
          value: SortType.nameAsc,
          child: Text(
            'Name (A-Z)',
            style: currentSort == SortType.nameAsc
                ? const TextStyle(fontWeight: FontWeight.bold)
                : null,
          ),
        ),
        PopupMenuItem(
          value: SortType.nameDesc,
          child: Text(
            'Name (Z-A)',
            style: currentSort == SortType.nameDesc
                ? const TextStyle(fontWeight: FontWeight.bold)
                : null,
          ),
        ),
      ],
    );
  }

  Widget _buildHikeList() {
    return Consumer<HikeViewModel>(
      builder: (context, viewModel, child) {
        if (viewModel.isLoading && viewModel.hikes.isEmpty) {
          return const Center(child: CircularProgressIndicator());
        }
        if (viewModel.hikes.isEmpty) {
          return const Center(child: Text('No hikes found. Tap + to add one!'));
        }
        return ListView.builder(
          itemCount: viewModel.hikes.length,
          itemBuilder: (context, index) {
            final hike = viewModel.hikes[index];
            return _buildHikeCard(context, hike);
          },
        );
      },
    );
  }

  Widget _buildHikeCard(BuildContext context, Hike hike) {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 8.0, vertical: 4.0),
      child: InkWell(
        onTap: () {
          Navigator.push(
            context,
            MaterialPageRoute(
              builder: (context) => HikeDetailScreen(hikeId: hike.id!),
            ),
          );
        },
        child: Padding(
          padding: const EdgeInsets.all(12.0),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                hike.name,
                style: const TextStyle(
                  fontSize: 18,
                  fontWeight: FontWeight.bold,
                ),
              ),
              const SizedBox(height: 4),
              Text('Location: ${hike.location}'),
              Text('Date: ${hike.date}'),
              const Divider(),
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceAround,
                children: [
                  _iconButton(
                    context,
                    label: 'Add Obs',
                    icon: Icons.add_comment,
                    color: Colors.blue,
                    onPressed: () {
                      Navigator.push(
                        context,
                        MaterialPageRoute(
                          builder: (context) =>
                              AddEditObservationScreen(hikeId: hike.id!),
                        ),
                      );
                    },
                  ),
                  _iconButton(
                    context,
                    label: 'Edit',
                    icon: Icons.edit,
                    color: Colors.orange,
                    onPressed: () {
                      Navigator.push(
                        context,
                        MaterialPageRoute(
                          builder: (context) => AddEditHikeScreen(hike: hike),
                        ),
                      );
                    },
                  ),
                  _iconButton(
                    context,
                    label: 'Delete',
                    icon: Icons.delete,
                    color: Colors.red,
                    onPressed: () => _confirmDelete(context, hike),
                  ),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _iconButton(
    BuildContext context, {
    required String label,
    required IconData icon,
    required Color color,
    required VoidCallback onPressed,
  }) {
    return TextButton.icon(
      icon: Icon(icon, size: 18, color: color),
      label: Text(label, style: TextStyle(color: color)),
      onPressed: onPressed,
      style: TextButton.styleFrom(
        padding: const EdgeInsets.symmetric(horizontal: 10),
      ),
    );
  }

  void _confirmDelete(BuildContext context, Hike hike) {
    showDialog(
      context: context,
      builder: (BuildContext ctx) {
        return AlertDialog(
          title: const Text('Delete Hike?'),
          content: Text(
            "Are you sure you want to delete '${hike.name}'?\n\nThis will also delete all its observations.",
          ),
          actions: [
            TextButton(
              child: const Text('Cancel'),
              onPressed: () => Navigator.of(ctx).pop(),
            ),
            TextButton(
              child: const Text('Delete', style: TextStyle(color: Colors.red)),
              onPressed: () {
                context.read<HikeViewModel>().deleteHike(hike.id!);
                Navigator.of(ctx).pop();
                ScaffoldMessenger.of(context).showSnackBar(
                  const SnackBar(content: Text('Hike deleted successfully')),
                );
              },
            ),
          ],
        );
      },
    );
  }
}
