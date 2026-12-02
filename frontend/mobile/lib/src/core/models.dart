typedef Json = Map<String, dynamic>;

enum UserRole {
  profissional,
  cliente;

  String get apiValue => name.toUpperCase();
  static UserRole from(String value) =>
      value == 'PROFISSIONAL' ? profissional : cliente;
}

class Session {
  const Session({
    required this.accessToken,
    required this.refreshToken,
    required this.userId,
    required this.role,
    required this.onboardingCompleted,
  });
  final String accessToken;
  final String refreshToken;
  final String userId;
  final UserRole role;
  final bool onboardingCompleted;
  factory Session.fromJson(Json json) => Session(
    accessToken: json['accessToken'] as String,
    refreshToken: json['refreshToken'] as String,
    userId: json['userId'] as String,
    role: UserRole.from(json['role'] as String),
    onboardingCompleted: json['onboardingCompleted'] as bool? ?? false,
  );
  Json toJson() => {
    'accessToken': accessToken,
    'refreshToken': refreshToken,
    'userId': userId,
    'role': role.apiValue,
    'onboardingCompleted': onboardingCompleted,
  };
}

class Profile {
  const Profile({
    required this.displayName,
    required this.birthDate,
    required this.cityId,
    required this.city,
    this.headline,
    this.bio,
    this.needsDescription,
  });
  final String displayName;
  final String birthDate;
  final int cityId;
  final String city;
  final String? headline;
  final String? bio;
  final String? needsDescription;
  factory Profile.fromJson(Json json) => Profile(
    displayName: json['displayName'] as String? ?? '',
    birthDate: json['birthDate'] as String? ?? '',
    cityId: (json['cityId'] as num?)?.toInt() ?? 0,
    city: json['city'] as String? ?? '',
    headline: json['headline'] as String?,
    bio: json['bio'] as String?,
    needsDescription: json['needsDescription'] as String?,
  );
}

class Me {
  const Me({
    required this.id,
    required this.fullName,
    required this.email,
    required this.role,
    required this.onboardingCompleted,
    required this.onboardingStep,
    required this.areas,
    required this.skills,
    required this.goals,
    this.profile,
  });
  final String id;
  final String fullName;
  final String email;
  final UserRole role;
  final bool onboardingCompleted;
  final int onboardingStep;
  final Profile? profile;
  final List<String> areas;
  final List<String> skills;
  final List<String> goals;
  String get displayName => profile?.displayName ?? fullName;
  factory Me.fromJson(Json json) => Me(
    id: json['id'] as String,
    fullName: json['fullName'] as String? ?? '',
    email: json['email'] as String? ?? '',
    role: UserRole.from(json['role'] as String),
    onboardingCompleted: json['onboardingCompleted'] as bool? ?? false,
    onboardingStep: (json['onboardingStep'] as num?)?.toInt() ?? 1,
    profile: json['profile'] == null
        ? null
        : Profile.fromJson(json['profile'] as Json),
    areas: stringList(json['areas']),
    skills: stringList(json['skills']),
    goals: stringList(json['goals']),
  );
}

class CatalogItem {
  const CatalogItem(this.id, this.name);
  final int id;
  final String name;
  factory CatalogItem.fromJson(Json json) =>
      CatalogItem((json['id'] as num).toInt(), json['name'] as String);
}

class City extends CatalogItem {
  const City(super.id, super.name, this.stateCode);
  final String stateCode;
  factory City.fromJson(Json json) => City(
    (json['id'] as num).toInt(),
    json['name'] as String,
    json['stateCode'] as String? ?? 'SE',
  );
}

class UserCardModel {
  const UserCardModel({
    required this.id,
    required this.displayName,
    required this.compatibility,
    required this.featuredSkills,
    required this.favorited,
    this.headline,
    this.city,
    this.miniBio,
  });
  final String id;
  final String displayName;
  final String? headline;
  final String? city;
  final String? miniBio;
  final int compatibility;
  final List<String> featuredSkills;
  final bool favorited;
  factory UserCardModel.fromJson(Json json) => UserCardModel(
    id: json['id'] as String,
    displayName: json['displayName'] as String? ?? '',
    headline: json['headline'] as String?,
    city: json['city'] as String?,
    miniBio: json['miniBio'] as String?,
    compatibility: (json['compatibility'] as num?)?.round() ?? 0,
    featuredSkills: stringList(json['featuredSkills']),
    favorited: json['favorited'] as bool? ?? false,
  );

  Json toJson() => {
    'id': id,
    'displayName': displayName,
    'headline': headline,
    'city': city,
    'miniBio': miniBio,
    'compatibility': compatibility,
    'featuredSkills': featuredSkills,
    'favorited': favorited,
  };
}

class PublicProfile {
  const PublicProfile({
    required this.id,
    required this.displayName,
    required this.role,
    required this.compatibility,
    required this.connectionStatus,
    required this.areas,
    required this.skills,
    required this.sharedInterests,
    required this.totalConnections,
    required this.yearsOfExperience,
    this.headline,
    this.city,
    this.bio,
  });
  final String id;
  final String displayName;
  final UserRole role;
  final String? headline;
  final String? city;
  final String? bio;
  final int compatibility;
  final String? connectionStatus;
  final List<String> areas;
  final List<String> skills;
  final List<String> sharedInterests;
  final int totalConnections;
  final int yearsOfExperience;
  factory PublicProfile.fromJson(Json json) => PublicProfile(
    id: json['id'] as String,
    displayName: json['displayName'] as String? ?? '',
    role: UserRole.from(json['role'] as String),
    headline: json['headline'] as String?,
    city: json['city'] as String?,
    bio: json['bio'] as String?,
    compatibility: (json['compatibility'] as num?)?.round() ?? 0,
    connectionStatus: json['connectionStatus'] as String?,
    areas: stringList(json['areas']),
    skills: stringList(json['skills']),
    sharedInterests: stringList(json['sharedInterests']),
    totalConnections: (json['totalConnections'] as num?)?.toInt() ?? 0,
    yearsOfExperience: (json['yearsOfExperience'] as num?)?.toInt() ?? 0,
  );
}

class ConnectionModel {
  const ConnectionModel({
    required this.id,
    required this.status,
    required this.personId,
    required this.displayName,
    this.message,
    this.headline,
    this.city,
  });
  final String id;
  final String status;
  final String? message;
  final String personId;
  final String displayName;
  final String? headline;
  final String? city;
  factory ConnectionModel.fromJson(Json json) {
    final person = json['person'] as Json? ?? {};
    return ConnectionModel(
      id: json['id'] as String,
      status: json['status'] as String? ?? '',
      message: json['message'] as String?,
      personId: person['id'] as String? ?? '',
      displayName: person['displayName'] as String? ?? '',
      headline: person['headline'] as String?,
      city: person['city'] as String?,
    );
  }
}

class ConversationModel {
  const ConversationModel({
    required this.id,
    required this.otherUserId,
    required this.displayName,
    required this.unreadCount,
    this.lastMessage,
    this.lastMessageAt,
  });
  final String id;
  final String otherUserId;
  final String displayName;
  final String? lastMessage;
  final String? lastMessageAt;
  final int unreadCount;
  factory ConversationModel.fromJson(Json json) => ConversationModel(
    id: json['id'] as String,
    otherUserId: json['otherUserId'] as String? ?? '',
    displayName: json['displayName'] as String? ?? '',
    lastMessage: json['lastMessage'] as String?,
    lastMessageAt: json['lastMessageAt'] as String?,
    unreadCount: (json['unreadCount'] as num?)?.toInt() ?? 0,
  );
}

class ChatMessage {
  const ChatMessage(this.id, this.senderId, this.content, this.createdAt);
  final String id;
  final String senderId;
  final String content;
  final String createdAt;
  factory ChatMessage.fromJson(Json json) => ChatMessage(
    json['id'] as String,
    json['senderId'] as String,
    json['content'] as String? ?? '',
    json['createdAt'] as String? ?? '',
  );
}

List<String> stringList(dynamic value) => (value as List<dynamic>? ?? const [])
    .map((item) => item.toString())
    .toList();
List<T> modelList<T>(dynamic value, T Function(Json) factory) =>
    (value as List<dynamic>? ?? const [])
        .map((item) => factory(item as Json))
        .toList();
