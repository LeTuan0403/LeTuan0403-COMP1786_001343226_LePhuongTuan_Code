import 'dart:io';
import 'package:flutter/material.dart';
import 'package:image_picker/image_picker.dart';
import 'package:intl/intl.dart';
import 'package:m_hike_flutter/helpers/image_helper.dart';
import 'package:m_hike_flutter/models/observation.dart';
import 'package:m_hike_flutter/viewmodels/observation_viewmodel.dart';
import 'package:provider/provider.dart';

class AddEditObservationScreen extends StatefulWidget {
  final int hikeId;
  final Observation? observation;
  const AddEditObservationScreen({
    super.key,
    required this.hikeId,
    this.observation,
  });

  @override
  State<AddEditObservationScreen> createState() =>
      _AddEditObservationScreenState();
}

class _AddEditObservationScreenState extends State<AddEditObservationScreen> {
  final _formKey = GlobalKey<FormState>();

  late TextEditingController _observationController;
  late TextEditingController _timeController;
  late TextEditingController _commentController;

  File? _pickedImageFile;
  String? _existingImagePath;
  bool _imageRemoved = false;

  bool get _isEditMode => widget.observation != null;

  @override
  void initState() {
    super.initState();
    _observationController = TextEditingController(
      text: widget.observation?.observationText,
    );
    _timeController = TextEditingController(
      text:
          widget.observation?.time ??
          DateFormat('yyyy-MM-dd HH:mm:ss').format(DateTime.now()),
    );
    _commentController = TextEditingController(
      text: widget.observation?.comment,
    );
    _existingImagePath = widget.observation?.imagePath;
  }

  @override
  void dispose() {
    _observationController.dispose();
    _timeController.dispose();
    _commentController.dispose();
    super.dispose();
  }

  Future<void> _selectDateTime(BuildContext context) async {
    final DateTime? pickedDate = await showDatePicker(
      context: context,
      initialDate: DateTime.now(),
      firstDate: DateTime(2000),
      lastDate: DateTime(2101),
    );

    if (pickedDate != null && mounted) {
      final TimeOfDay? pickedTime = await showTimePicker(
        context: context,
        initialTime: TimeOfDay.fromDateTime(DateTime.now()),
      );

      if (pickedTime != null) {
        final DateTime combined = DateTime(
          pickedDate.year,
          pickedDate.month,
          pickedDate.day,
          pickedTime.hour,
          pickedTime.minute,
        );
        setState(() {
          _timeController.text = DateFormat(
            'yyyy-MM-dd HH:mm:ss',
          ).format(combined);
        });
      }
    }
  }

  Future<void> _pickImage(ImageSource source) async {
    final file = await ImageHelper.pickImage(source);
    if (file != null) {
      setState(() {
        _pickedImageFile = file;
        _imageRemoved = false;
      });
    }
  }

  void _showImagePickerOptions(BuildContext context) {
    showModalBottomSheet(
      context: context,
      builder: (ctx) {
        return SafeArea(
          child: Wrap(
            children: <Widget>[
              ListTile(
                leading: const Icon(Icons.photo_library),
                title: const Text('From Gallery'),
                onTap: () {
                  _pickImage(ImageSource.gallery);
                  Navigator.of(ctx).pop();
                },
              ),
              ListTile(
                leading: const Icon(Icons.photo_camera),
                title: const Text('Take Photo'),
                onTap: () {
                  _pickImage(ImageSource.camera);
                  Navigator.of(ctx).pop();
                },
              ),
            ],
          ),
        );
      },
    );
  }

  void _removeImage() {
    setState(() {
      _pickedImageFile = null;
      _existingImagePath = null;
      _imageRemoved = true;
    });
  }

  Future<void> _saveObservation() async {
    if (_formKey.currentState!.validate()) {
      String? finalImagePath;

      if (_pickedImageFile != null) {
        finalImagePath = await ImageHelper.saveImageToAppDirectory(
          _pickedImageFile!,
        );
        if (_isEditMode && widget.observation?.imagePath != null) {
          await ImageHelper.deleteImage(widget.observation!.imagePath);
        }
      } else if (_existingImagePath != null) {
        finalImagePath = _existingImagePath;
      } else if (_imageRemoved && _isEditMode) {
        await ImageHelper.deleteImage(widget.observation!.imagePath);
        finalImagePath = null;
      }

      final obs = Observation(
        id: widget.observation?.id,
        hikeId: widget.hikeId,
        observationText: _observationController.text,
        time: _timeController.text,
        comment: _commentController.text,
        imagePath: finalImagePath,
      );

      bool success = false;
      String message = '';
      final viewModel = context.read<ObservationViewModel>();

      if (_isEditMode) {
        success = await viewModel.updateObservation(obs);
        message = 'Observation updated';
      } else {
        success = await viewModel.addObservation(obs);
        message = 'Observation saved';
      }

      if (!mounted) return;
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(SnackBar(content: Text(message)));
      if (success) {
        Navigator.of(context).pop();
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text(_isEditMode ? 'Edit Observation' : 'Add Observation'),
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16.0),
        child: Form(
          key: _formKey,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              _buildTextFormField(
                controller: _observationController,
                label: 'Observation*',
                icon: Icons.visibility,
                maxLines: 4,
                validator: (val) =>
                    val!.isEmpty ? 'Observation text is required' : null,
              ),
              _buildTextFormField(
                controller: _timeController,
                label: 'Time of Observation*',
                icon: Icons.access_time,
                readOnly: true,
                onTap: () => _selectDateTime(context),
                validator: (val) => val!.isEmpty ? 'Time is required' : null,
              ),
              _buildTextFormField(
                controller: _commentController,
                label: 'Comments',
                icon: Icons.comment,
                maxLines: 3,
              ),
              const SizedBox(height: 16),
              _buildImagePreview(),
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceEvenly,
                children: [
                  TextButton.icon(
                    icon: const Icon(Icons.image),
                    label: const Text('Add Image'),
                    onPressed: () => _showImagePickerOptions(context),
                  ),
                  if (_pickedImageFile != null || _existingImagePath != null)
                    TextButton.icon(
                      icon: const Icon(Icons.delete_forever, color: Colors.red),
                      label: const Text(
                        'Remove',
                        style: TextStyle(color: Colors.red),
                      ),
                      onPressed: _removeImage,
                    ),
                ],
              ),
              const SizedBox(height: 24),
              ElevatedButton(
                onPressed: _saveObservation,
                style: ElevatedButton.styleFrom(
                  padding: const EdgeInsets.symmetric(vertical: 16.0),
                  backgroundColor: Theme.of(context).colorScheme.primary,
                  foregroundColor: Theme.of(context).colorScheme.onPrimary,
                ),
                child: Text(
                  _isEditMode ? 'Update' : 'Save',
                  style: const TextStyle(fontSize: 18),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildImagePreview() {
    Widget content = Container(
      height: 150,
      width: double.infinity,
      decoration: BoxDecoration(
        border: Border.all(color: Colors.grey),
        borderRadius: BorderRadius.circular(12),
      ),
      child: const Center(
        child: Text('No image selected.', textAlign: TextAlign.center),
      ),
    );

    if (_pickedImageFile != null) {
      content = Image.file(
        _pickedImageFile!,
        height: 200,
        width: double.infinity,
        fit: BoxFit.cover,
      );
    } else if (_existingImagePath != null) {
      content = Image.file(
        File(_existingImagePath!),
        height: 200,
        width: double.infinity,
        fit: BoxFit.cover,
      );
    }

    return ClipRRect(borderRadius: BorderRadius.circular(12), child: content);
  }

  Widget _buildTextFormField({
    required TextEditingController controller,
    required String label,
    required IconData icon,
    String? Function(String?)? validator,
    bool readOnly = false,
    VoidCallback? onTap,
    int? maxLines = 1,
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
      ),
    );
  }
}
