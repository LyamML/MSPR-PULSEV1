# Sécurité et confidentialité

Ces règles reprennent les conditions bloquantes du sujet (HAC-ACC-001 §12) : une seule non respectée suffit à
faire refuser V1. Elles valent pour le code, les tests, les journaux applicatifs et les documents.

- **Identité** : elle vient du jeton, vérifié côté serveur à chaque requête protégée. Les routes personnelles
  (`/me/…`) ne prennent aucun identifiant d'utilisateur : changer un id ne donne jamais accès aux préférences,
  objectifs, participations ou métriques d'un autre.
- **Droits** : contrôlés dans `pulse-api`. Un USER reçoit 403 sur toute route d'administration, même appelée
  directement ; l'interface masque en plus les boutons qu'il ne peut pas utiliser.
- **Données sensibles** : les réponses d'API, les écrans d'erreur et les journaux (`log`) ne contiennent jamais
  de mot de passe, de jeton, d'en-tête `Authorization` ni de donnée individuelle superflue.
- **Erreurs** : 400, 401, 403 et 503 sont traitées chacune explicitement, avec un message compréhensible, sans
  stack trace, chemin ni configuration. Une indisponibilité (503) s'affiche autrement qu'un refus
  d'identifiants (401).
- **Entrées** : validées par l'API, quelle que soit la validation du front.
- **Données** : uniquement les données fictives de HAC-DATA-001 et les identifiants de démonstration ; aucun
  secret réel dans le dépôt ; aucun accès pour l'employeur ; aucun classement nominatif.
