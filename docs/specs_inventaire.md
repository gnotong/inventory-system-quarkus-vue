# Spécifications : Système de Gestion d'Inventaire

## 🏗 Structure du Projet
- **Type** : Monorepo
- **Dossiers** : `/backend` (Quarkus), `/frontend` (VueJS), `/docker` (Config commune)

## 🔧 Backend (Quarkus + Hibernate)
- **Entité Component** : id, name, reference, quantity, category_id.
- **Entité Category** : id, label.
- **API** : REST JSON avec validation des entrées.
- **DB** : PostgreSQL (via Hibernate Panache).

## 🎨 Frontend (VueJS 3 + Pinia)
- **UI** : Dashboard de gestion de stock.
- **Components** : Table de composants, Formulaire d'ajout, Filtres par catégorie.
- **Style** : Tailwind CSS.

## 🐳 Déploiement
- **Docker** : Chaque service doit avoir son Dockerfile.
- **Compose** : Un `docker-compose.yml` à la racine liant le tout sur un réseau interne.