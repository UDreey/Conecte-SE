import 'package:material_ui/material_ui.dart';

// Tokens do sistema visual Conecte-SE 50+.
const appBackground = Color(0xFFF4F8FC);
const appSurface = Color(0xFFFFFFFF);
const appText = Color(0xFF143C81);
const appSecondaryText = Color(0xFF526B81);
const appAccent = Color(0xFF08B8B4);
const appAccentStrong = Color(0xFF075FD4);
const appAccentSoft = Color(0xFFE5F8F8);
const appAccentBlueSoft = Color(0xFFEAF2FF);
const appOnAccent = Color(0xFFFFFFFF);
const appSeparator = Color(0xFFD7E6EF);
const appDisabled = Color(0xFF8297B1);
const appError = Color(0xFFB42318);
const appErrorSoft = Color(0xFFFFEFED);
const appSuccess = Color(0xFF07877F);
const appHighlight = Color(0xFFF2C94C);
const appBrandGradientStart = Color(0xFF08B8B4);
const appBrandGradientEnd = Color(0xFF075FD4);
const appAvatarWarm = Color(0xFFF2E5DC);
const appAvatarCool = Color(0xFFDDEBFA);

// Aliases mantidos para os componentes existentes.
const brandGreen = appAccentStrong;
const brandMint = appAccentBlueSoft;
const brandInk = appText;
const warmBackground = appBackground;

ThemeData buildTheme() {
  final scheme =
      ColorScheme.fromSeed(
        seedColor: appAccentStrong,
        brightness: Brightness.light,
        surface: appSurface,
      ).copyWith(
        primary: appAccentStrong,
        onPrimary: appOnAccent,
        secondary: appAccent,
        onSecondary: appOnAccent,
        surface: appSurface,
        onSurface: appText,
        error: appError,
        outline: appSeparator,
      );
  const textTheme = TextTheme(
    displayLarge: TextStyle(
      fontSize: 36,
      height: 1.12,
      fontWeight: FontWeight.w800,
      color: appText,
    ),
    headlineMedium: TextStyle(
      fontSize: 24,
      height: 1.2,
      fontWeight: FontWeight.w800,
      color: appText,
    ),
    titleLarge: TextStyle(
      fontSize: 18,
      height: 1.25,
      fontWeight: FontWeight.w700,
      color: appText,
    ),
    bodyLarge: TextStyle(fontSize: 16, height: 1.45, color: appText),
    bodyMedium: TextStyle(fontSize: 14, height: 1.45, color: appText),
    labelLarge: TextStyle(
      fontSize: 12,
      height: 1.3,
      fontWeight: FontWeight.w700,
      color: appText,
    ),
    bodySmall: TextStyle(fontSize: 12, height: 1.4, color: appSecondaryText),
  );
  return ThemeData(
    useMaterial3: true,
    colorScheme: scheme,
    textTheme: textTheme,
    scaffoldBackgroundColor: appBackground,
    disabledColor: appDisabled,
    dividerColor: appSeparator,
    appBarTheme: const AppBarTheme(
      backgroundColor: appBackground,
      foregroundColor: appText,
      elevation: 0,
      centerTitle: false,
      titleTextStyle: TextStyle(
        fontSize: 20,
        fontWeight: FontWeight.w800,
        color: appText,
      ),
    ),
    inputDecorationTheme: InputDecorationTheme(
      filled: true,
      fillColor: appSurface,
      labelStyle: const TextStyle(color: appSecondaryText),
      hintStyle: const TextStyle(color: appDisabled),
      prefixIconColor: appAccentStrong,
      suffixIconColor: appSecondaryText,
      contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 15),
      border: OutlineInputBorder(
        borderRadius: BorderRadius.circular(14),
        borderSide: const BorderSide(color: appSeparator),
      ),
      enabledBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(14),
        borderSide: const BorderSide(color: appSeparator),
      ),
      focusedBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(14),
        borderSide: const BorderSide(color: appAccentStrong, width: 2),
      ),
    ),
    filledButtonTheme: FilledButtonThemeData(
      style: FilledButton.styleFrom(
        backgroundColor: appAccentStrong,
        foregroundColor: appOnAccent,
        disabledBackgroundColor: appDisabled,
        minimumSize: const Size.fromHeight(52),
        textStyle: const TextStyle(fontSize: 14, fontWeight: FontWeight.w700),
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(14)),
      ),
    ),
    outlinedButtonTheme: OutlinedButtonThemeData(
      style: OutlinedButton.styleFrom(
        foregroundColor: appAccentStrong,
        side: const BorderSide(color: appSeparator),
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(14)),
      ),
    ),
    chipTheme: const ChipThemeData(
      backgroundColor: appSurface,
      selectedColor: appAccentBlueSoft,
      side: BorderSide(color: appSeparator),
      labelStyle: TextStyle(color: appText, fontWeight: FontWeight.w600),
      secondaryLabelStyle: TextStyle(
        color: appAccentStrong,
        fontWeight: FontWeight.w700,
      ),
    ),
    cardTheme: CardThemeData(
      color: appSurface,
      elevation: 0,
      margin: EdgeInsets.zero,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(20),
        side: const BorderSide(color: appSeparator),
      ),
    ),
    navigationBarTheme: const NavigationBarThemeData(
      backgroundColor: appSurface,
      indicatorColor: appAccentBlueSoft,
      iconTheme: WidgetStatePropertyAll(IconThemeData(color: appAccentStrong)),
      labelTextStyle: WidgetStatePropertyAll(
        TextStyle(color: appText, fontSize: 12, fontWeight: FontWeight.w700),
      ),
    ),
    progressIndicatorTheme: const ProgressIndicatorThemeData(
      color: appAccentStrong,
      linearTrackColor: appAccentBlueSoft,
    ),
  );
}
