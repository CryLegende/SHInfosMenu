<div align="center">

<img src="assets/logo.png" alt="SkyHand" width="140">

# SHInfosMenu

*Ouvre un menu d'informations sur un joueur.*

<img src="https://img.shields.io/badge/Paper-26.4-f2a900?style=for-the-badge" alt="Paper 26.4"> <img src="https://img.shields.io/badge/Java-25-e76f00?style=for-the-badge" alt="Java 25"> <img src="https://img.shields.io/badge/SkyHand-Opale-3aa655?style=for-the-badge" alt="SkyHand Opale">

</div>

---

## Présentation

Ouvre un menu d'informations sur un joueur.

Depuis la fiche, on peut aussi le rejoindre (`/tpa`), voir ses warps (`/is warps`) ou le défier (`/duel`) : ces boutons
sont dans `menu.yml`, avec une liste `show_if` qui les cache quand ils ne peuvent pas marcher (soi-même, joueur absent,
île sans warp). Sur un joueur absent, `/infos` donne sa dernière visite et le lien de son profil.

Deux autres boutons servent aussi sur un joueur absent : l'ignorer (`/ignore`, rouge : non ignoré, vert : ignoré ; le même
clic bascule) et le signaler au staff (`/signaler`). Aucun n'est montré sur sa propre fiche.

Utilisé sur : **Opale**.

## Dépendances

- Obligatoires : `PlaceholderAPI`
- Optionnelles : `SHIgnore` (bouton Ignorer), `SHSkins` (tête du joueur avec son skin dans le menu, sinon tête sans texture : Steve ou Alex)

## Commandes

| Commande | Alias | Description | Permission |
|---|---|---|---|
| `/infos <joueur>` | — | Ouvre le menu d'informations pour un joueur. Joueurs seulement. | `shinfosmenu.use` |
| `/shinfosmenu reload` | — | Recharge `config.yml`, `menu.yml` et `messages.yml`. Marche aussi depuis la console. | `shinfosmenu.admin.reload` |

Les pseudos tapés sont reconnus sans tenir compte des majuscules (joueur connecté, ou déjà venu). Un joueur connecté que l'appelant ne peut pas voir (vanish) est traité comme un joueur hors ligne.

## Permissions

| Permission | Description | Par défaut |
|---|---|---|
| `shinfosmenu.use` | Ouvrir le menu avec `/infos` | `op` |
| `shinfosmenu.admin` | Toutes les commandes d'administration (parent de la suivante) | `op` |
| `shinfosmenu.admin.reload` | Recharger la configuration | `false` |

## Configuration

Fichiers par défaut, avec des valeurs d'exemple. Cliquez sur un fichier pour l'ouvrir :

<pre>
plugins/SHInfosMenu/
├── <a href="src/main/resources/config.yml">config.yml</a>
├── <a href="src/main/resources/menu.yml">menu.yml</a>
└── <a href="src/main/resources/messages.yml">messages.yml</a>
</pre>

Les options nouvelles du jar sont ajoutées seules aux trois fichiers, sauf dans `items` de `menu.yml` : les boutons sont ceux du serveur. Un fichier illisible annule un rechargement ; au démarrage, celui du jar le remplace jusqu'à sa correction.

## Compilation

Java 25 et Maven :

```bash
mvn clean package
```

Le pom parent et les classes communes viennent de [SHSocle](https://github.com/CryLegende/SHSocle) : `mvn install` dans son dossier avant la première compilation.

Le jar est généré dans `target/`.

SHSkins doit être installé dans le dépôt Maven local (`mvn install` dans `SHSkins-Velocity`).

---

<div align="center">

<sub>Développé par <b>Cry_Legende</b> pour le serveur <b>SkyHand</b> · Tous droits réservés</sub>

</div>
