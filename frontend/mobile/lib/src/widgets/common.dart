import 'package:material_ui/material_ui.dart';

import '../theme.dart';

class Brand extends StatelessWidget {
  const Brand({super.key, this.compact = false});
  final bool compact;
  @override
  Widget build(BuildContext context) => Row(
    mainAxisSize: MainAxisSize.min,
    children: [
      Container(
        width: compact ? 34 : 42,
        height: compact ? 34 : 42,
        decoration: BoxDecoration(
          color: brandGreen,
          borderRadius: BorderRadius.circular(13),
        ),
        child: const Icon(Icons.hub_outlined, color: Colors.white),
      ),
      const SizedBox(width: 10),
      Text(
        'Conecte-SE',
        style: TextStyle(
          color: brandInk,
          fontSize: compact ? 20 : 25,
          fontWeight: FontWeight.w800,
          letterSpacing: -.5,
        ),
      ),
    ],
  );
}

class PageIntro extends StatelessWidget {
  const PageIntro(this.eyebrow, this.title, this.detail, {super.key});
  final String eyebrow;
  final String title;
  final String detail;
  @override
  Widget build(BuildContext context) => Column(
    crossAxisAlignment: CrossAxisAlignment.start,
    children: [
      Text(
        eyebrow.toUpperCase(),
        style: const TextStyle(
          color: brandGreen,
          fontSize: 12,
          fontWeight: FontWeight.w800,
          letterSpacing: 1.2,
        ),
      ),
      const SizedBox(height: 5),
      Text(
        title,
        style: Theme.of(context).textTheme.headlineMedium
            ?.copyWith(color: brandInk, fontWeight: FontWeight.w800),
      ),
      const SizedBox(height: 6),
      Text(
        detail,
        style: const TextStyle(
          color: Color(0xFF60726C),
          fontSize: 15,
          height: 1.35,
        ),
      ),
    ],
  );
}

class PersonAvatar extends StatelessWidget {
  const PersonAvatar(this.name, {super.key, this.radius = 26});
  final String name;
  final double radius;
  @override
  Widget build(BuildContext context) {
    final parts = name.trim().split(RegExp(r'\s+'));
    final initials = parts
        .where((e) => e.isNotEmpty)
        .take(2)
        .map((e) => e[0].toUpperCase())
        .join();
    return CircleAvatar(
      radius: radius,
      backgroundColor: brandMint,
      foregroundColor: brandGreen,
      child: Text(
        initials,
        style: TextStyle(fontWeight: FontWeight.w800, fontSize: radius * .62),
      ),
    );
  }
}

class ErrorNotice extends StatelessWidget {
  const ErrorNotice(this.message, {super.key});
  final String message;
  @override
  Widget build(BuildContext context) => Container(
    width: double.infinity,
    padding: const EdgeInsets.all(13),
    decoration: BoxDecoration(
      color: const Color(0xFFFFEDEA),
      borderRadius: BorderRadius.circular(12),
    ),
    child: Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        const Icon(Icons.error_outline, color: Color(0xFFA73528), size: 20),
        const SizedBox(width: 9),
        Expanded(
          child: Text(
            message,
            style: const TextStyle(color: Color(0xFF80291F)),
          ),
        ),
      ],
    ),
  );
}

class EmptyState extends StatelessWidget {
  const EmptyState({
    super.key,
    required this.icon,
    required this.title,
    required this.detail,
  });
  final IconData icon;
  final String title;
  final String detail;
  @override
  Widget build(BuildContext context) => Center(
    child: Padding(
      padding: const EdgeInsets.all(32),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          Icon(icon, size: 48, color: brandGreen),
          const SizedBox(height: 14),
          Text(
            title,
            textAlign: TextAlign.center,
            style: const TextStyle(
              fontSize: 19,
              color: brandInk,
              fontWeight: FontWeight.w700,
            ),
          ),
          const SizedBox(height: 7),
          Text(
            detail,
            textAlign: TextAlign.center,
            style: const TextStyle(color: Color(0xFF64766F), height: 1.4),
          ),
        ],
      ),
    ),
  );
}

String readableError(Object error) =>
    error.toString().replaceFirst('Exception: ', '');
