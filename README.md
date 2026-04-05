🍲 MealLab - Java Recipe Discovery App


📝 Description:
MealLab is a desktop application designed to bridge the gap between hungry users and global cuisine. By leveraging the TheMealDB REST API, the app allows users to explore thousands of recipes through an intuitive interface. It features local data persistence using JSON, ensuring that your favorite meals are always just a click away, even across sessions.

🚀 Key Features
Dynamic Search: Search for recipes by name or filter by a specific main ingredient.

Inspiration Generator: A "Random Recipe" feature for those undecided moments.

Personal Cookbook: Add recipes to your Favorites or mark them as Cooked.

Data Persistence: Saves user preferences locally in structured .json files.

Robust Error Handling: Managed API downtime and invalid search queries gracefully.

🛠️ Tech Stack & Tools
Language: Java (JDK 17+)

Build Tool: Maven (Dependency Management)

Architecture: Modular Monolith

API: TheMealDB

Data Format: JSON (for API responses and local storage)

IDE: Eclipse

📦 Installation & Setup
Clone the repository:
git clone https://github.com/puroguraman/MealLab.git

Navigate to the project folder:
cd meal-lab-app

Build the project with Maven:
mvn clean install
