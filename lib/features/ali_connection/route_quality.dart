/// Pure route-selection policy. Transport adapters must supply measured results.
class RouteQuality {
  const RouteQuality({
    required this.id,
    required this.authorized,
    required this.attempts,
    required this.successes,
    required this.latencyMs,
    required this.serviceAccess,
  });

  final String id;
  final bool authorized;
  final int attempts;
  final int successes;
  final int latencyMs;
  final Map<String, bool> serviceAccess;

  bool get valid => authorized &&
      attempts >= 3 &&
      successes >= 0 &&
      successes <= attempts &&
      successes / attempts >= 0.8 &&
      latencyMs >= 0;

  double score(Set<String> requiredServices) {
    if (!valid || !requiredServices.every((s) => serviceAccess[s] == true)) {
      return double.negativeInfinity;
    }
    return 100 * successes / attempts - (latencyMs / 100).clamp(0, 30);
  }
}

RouteQuality? selectRoute(
  Iterable<RouteQuality> candidates, {
  required Set<String> requiredServices,
  String? currentId,
  double hysteresis = 8,
}) {
  final eligible = candidates
      .where((r) => r.score(requiredServices).isFinite)
      .toList()
    ..sort((a, b) {
      final score = b.score(requiredServices).compareTo(a.score(requiredServices));
      return score == 0 ? a.id.compareTo(b.id) : score;
    });
  if (eligible.isEmpty) return null;
  final best = eligible.first;
  for (final route in eligible) {
    if (route.id == currentId &&
        best.score(requiredServices) - route.score(requiredServices) < hysteresis) {
      return route;
    }
  }
  return best;
}
