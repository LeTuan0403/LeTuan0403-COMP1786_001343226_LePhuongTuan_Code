import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:m_hike_flutter/models/hike.dart';
import 'package:m_hike_flutter/viewmodels/hike_viewmodel.dart';
import 'package:provider/provider.dart';

class AddEditHikeScreen extends StatefulWidget {
  final Hike? hike;
  const AddEditHikeScreen({super.key, this.hike});

  @override
  State<AddEditHikeScreen> createState() => _AddEditHikeScreenState();
}

class _AddEditHikeScreenState extends State<AddEditHikeScreen> {
  final _formKey = GlobalKey<FormState>();

  late TextEditingController _nameController;
  late TextEditingController _locationController;
  late TextEditingController _dateController;
  late TextEditingController _lengthController;
  late TextEditingController _difficultyController;
  late TextEditingController _descriptionController;
  late TextEditingController _terrainController;
  late TextEditingController _weatherController;
  bool _parkingAvailable = false;

  bool get _isEditMode => widget.hike != null;

  @override
  void initState() {
    super.initState();
    _nameController = TextEditingController(text: widget.hike?.name);
    _locationController = TextEditingController(text: widget.hike?.location);
    _dateController = TextEditingController(text: widget.hike?.date);
    _lengthController = TextEditingController(text: widget.hike?.length);
    _difficultyController = TextEditingController(
      text: widget.hike?.difficulty,
    );
    _descriptionController = TextEditingController(
      text: widget.hike?.description,
    );
    _terrainController = TextEditingController(text: widget.hike?.terrain);
    _weatherController = TextEditingController(text: widget.hike?.weather);
    _parkingAvailable = widget.hike?.parking ?? false;
  }

  @override
  void dispose() {
    _nameController.dispose();
    _locationController.dispose();
    _dateController.dispose();
    _lengthController.dispose();
    _difficultyController.dispose();
    _descriptionController.dispose();
    _terrainController.dispose();
    _weatherController.dispose();
    super.dispose();
  }

  Future<void> _selectDate(BuildContext context) async {
    final DateTime? picked = await showDatePicker(
      context: context,
      initialDate: DateTime.now(),
      firstDate: DateTime(2000),
      lastDate: DateTime(2101),
    );
    if (picked != null) {
      setState(() {
        _dateController.text = DateFormat('yyyy-MM-dd').format(picked);
      });
    }
  }

  Future<void> _saveHike() async {
    if (_formKey.currentState!.validate()) {
      final hike = Hike(
        id: widget.hike?.id,
        name: _nameController.text,
        location: _locationController.text,
        date: _dateController.text,
        parking: _parkingAvailable,
        length: _lengthController.text,
        difficulty: _difficultyController.text,
        description: _descriptionController.text,
        terrain: _terrainController.text,
        weather: _weatherController.text,
      );

      bool success = false;
      String message = '';

      if (_isEditMode) {
        success = await context.read<HikeViewModel>().updateHike(hike);
        message = success ? 'Hike updated successfully' : 'Error updating hike';
      } else {
        success = await context.read<HikeViewModel>().addHike(hike);
        message = success ? 'Hike saved successfully' : 'Error saving hike';
      }

      if (!mounted) return;
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(SnackBar(content: Text(message)));
      if (success) {
        Navigator.of(context).pop();
      }
    } else {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Please fill all required fields')),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text(_isEditMode ? 'Update Hike' : 'Add New Hike')),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16.0),
        child: Form(
          key: _formKey,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              _buildTextFormField(
                controller: _nameController,
                label: 'Name*',
                icon: Icons.hiking,
                validator: (val) => val!.isEmpty ? 'Name is required' : null,
              ),
              _buildTextFormField(
                controller: _locationController,
                label: 'Location*',
                icon: Icons.location_on,
                validator: (val) =>
                    val!.isEmpty ? 'Location is required' : null,
              ),
              _buildTextFormField(
                controller: _dateController,
                label: 'Date of the Hike*',
                icon: Icons.calendar_today,
                readOnly: true,
                onTap: () => _selectDate(context),
                validator: (val) => val!.isEmpty ? 'Date is required' : null,
              ),
              _buildTextFormField(
                controller: _lengthController,
                label: 'Length (km)*',
                icon: Icons.linear_scale,
                keyboardType: TextInputType.number,
                validator: (val) => val!.isEmpty ? 'Length is required' : null,
              ),
              _buildTextFormField(
                controller: _difficultyController,
                label: 'Difficulty (e.g., Easy, Medium, Hard)*',
                icon: Icons.speed,
                validator: (val) =>
                    val!.isEmpty ? 'Difficulty is required' : null,
              ),
              SwitchListTile(
                title: const Text('Parking Available'),
                value: _parkingAvailable,
                onChanged: (bool value) {
                  setState(() {
                    _parkingAvailable = value;
                  });
                },
                secondary: Icon(
                  Icons.local_parking,
                  color: Theme.of(context).colorScheme.primary,
                ),
              ),
              const SizedBox(height: 16),
              _buildTextFormField(
                controller: _descriptionController,
                label: 'Description',
                icon: Icons.description,
                maxLines: 3,
              ),
              _buildTextFormField(
                controller: _terrainController,
                label: 'Terrain (e.g., Forest, Mountain)',
                icon: Icons.terrain,
              ),
              _buildTextFormField(
                controller: _weatherController,
                label: 'Weather (e.g., Sunny, Cloudy)',
                icon: Icons.cloud,
              ),
              const SizedBox(height: 24),
              ElevatedButton(
                onPressed: _saveHike,
                style: ElevatedButton.styleFrom(
                  padding: const EdgeInsets.symmetric(vertical: 16.0),
                  backgroundColor: Theme.of(context).colorScheme.primary,
                  foregroundColor: Theme.of(context).colorScheme.onPrimary,
                ),
                child: Text(
                  _isEditMode ? 'Update Hike' : 'Save Hike',
                  style: const TextStyle(fontSize: 18),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildTextFormField({
    required TextEditingController controller,
    required String label,
    required IconData icon,
    String? Function(String?)? validator,
    bool readOnly = false,
    VoidCallback? onTap,
    int? maxLines = 1,
    TextInputType? keyboardType,
  }) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 8.0),
      child: TextFormField(
        controller: controller,
        decoration: InputDecoration(
          labelText: label,
          prefixIcon: Icon(icon),
          border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
        ),
        validator: validator,
        readOnly: readOnly,
        onTap: onTap,
        maxLines: maxLines,
        keyboardType: keyboardType,
      ),
    );
  }
}
