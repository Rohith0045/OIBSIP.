package com.example.quizapp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuizRepository {

    public static List<Question> getRawQuestions() {
        List<Question> list = new ArrayList<>();

        // Question 1
        list.add(new Question(
                1,
                "Which planet in our solar system is known as the 'Red Planet'?",
                new ArrayList<>(List.of("Venus", "Mars", "Jupiter", "Saturn")),
                1,
                "Science & Astronomy",
                "Mars appears red because of the iron oxide (rust) on its surface."
        ));

        // Question 2
        list.add(new Question(
                2,
                "What element does the chemical symbol 'Au' stand for?",
                new ArrayList<>(List.of("Silver", "Gold", "Aluminum", "Copper")),
                1,
                "Chemistry",
                "Au comes from the Latin word 'Aurum', meaning shining dawn."
        ));

        // Question 3
        list.add(new Question(
                3,
                "Who invented the World Wide Web in 1989?",
                new ArrayList<>(List.of("Tim Berners-Lee", "Alan Turing", "Bill Gates", "Steve Jobs")),
                0,
                "Technology",
                "Tim Berners-Lee invented the WWW while working at CERN in 1989."
        ));

        // Question 4
        list.add(new Question(
                4,
                "What is the largest organ in the human body?",
                new ArrayList<>(List.of("Liver", "Brain", "Skin", "Heart")),
                2,
                "Biology",
                "The skin accounts for about 16% of total human body weight."
        ));

        // Question 5
        list.add(new Question(
                5,
                "Which ocean is the largest and deepest on Earth?",
                new ArrayList<>(List.of("Atlantic Ocean", "Indian Ocean", "Arctic Ocean", "Pacific Ocean")),
                3,
                "Geography",
                "The Pacific Ocean covers over 30% of the Earth's surface."
        ));

        // Question 6
        list.add(new Question(
                6,
                "In programming, what does 'CPU' stand for?",
                new ArrayList<>(List.of("Central Processing Unit", "Computer Processing Unit", "Control Program Unit", "Core Power Unit")),
                0,
                "Technology",
                "The CPU performs basic arithmetic, logic, controlling, and input/output operations."
        ));

        // Question 7
        list.add(new Question(
                7,
                "What year did the Titanic sink in the North Atlantic Ocean?",
                new ArrayList<>(List.of("1905", "1912", "1918", "1923")),
                1,
                "History",
                "The RMS Titanic struck an iceberg and sank on April 15, 1912."
        ));

        // Question 8
        list.add(new Question(
                8,
                "Which gas do plants absorb from the atmosphere during photosynthesis?",
                new ArrayList<>(List.of("Oxygen", "Nitrogen", "Carbon Dioxide", "Hydrogen")),
                2,
                "Botany & Science",
                "Plants absorb carbon dioxide and release oxygen as a byproduct."
        ));

        // Question 9
        list.add(new Question(
                9,
                "What is the hard substance that forms the main component of human bones?",
                new ArrayList<>(List.of("Calcium Phosphate", "Sodium Chloride", "Potassium Nitrate", "Iron Oxide")),
                0,
                "Human Biology",
                "Bone matrix is composed mostly of calcium phosphate and collagen fibers."
        ));

        // Question 10
        list.add(new Question(
                10,
                "Who wrote the famous play 'Romeo and Juliet'?",
                new ArrayList<>(List.of("Charles Dickens", "William Shakespeare", "Mark Twain", "Jane Austen")),
                1,
                "Literature",
                "William Shakespeare wrote Romeo and Juliet early in his career around 1595."
        ));

        // Question 11 (Bonus)
        list.add(new Question(
                11,
                "Which country is home to the ancient landmark of Machu Picchu?",
                new ArrayList<>(List.of("Brazil", "Chile", "Peru", "Colombia")),
                2,
                "World Geography",
                "Machu Picchu is a 15th-century Inca citadel located in the Eastern Cordillera of southern Peru."
        ));

        // Question 12 (Bonus)
        list.add(new Question(
                12,
                "What is the speed of light in a vacuum approximately?",
                new ArrayList<>(List.of("300,000 km/s", "150,000 km/s", "1,000,000 km/s", "30,000 km/s")),
                0,
                "Physics",
                "Light travels in vacuum at an exact speed of 299,792,458 meters per second."
        ));

        return list;
    }

    public static List<Question> getShuffledQuizSet() {
        List<Question> rawList = getRawQuestions();
        List<Question> shuffledList = new ArrayList<>();

        for (Question q : rawList) {
            List<String> shuffledOptions = new ArrayList<>(q.getOptions());
            String correctText = q.getOptions().get(q.getCorrectAnswerIndex());
            
            Collections.shuffle(shuffledOptions);
            int newCorrectIndex = shuffledOptions.indexOf(correctText);

            shuffledList.add(new Question(
                    q.getId(),
                    q.getQuestionText(),
                    shuffledOptions,
                    newCorrectIndex,
                    q.getCategory(),
                    q.getExplanation()
            ));
        }

        Collections.shuffle(shuffledList);
        // Return 10 questions for a standard quiz round
        if (shuffledList.size() > 10) {
            return new ArrayList<>(shuffledList.subList(0, 10));
        }
        return shuffledList;
    }
}
