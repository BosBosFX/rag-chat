-- Seed sample documents for knowledge base
-- These documents will be chunked and embedded when the application starts

-- Document 1: Machine Learning Introduction
INSERT INTO documents (id, title, content, source, file_name, file_type, metadata, is_active, created_by) VALUES
('11111111-1111-1111-1111-111111111111',
 'Introduction to Machine Learning',
 'Machine learning is a subset of artificial intelligence that enables computers to learn from data without being explicitly programmed. It uses algorithms to identify patterns and make predictions based on historical data.

There are three main types of machine learning: supervised learning, unsupervised learning, and reinforcement learning. Supervised learning involves training a model on labeled data, where the correct answers are known. The model learns to map inputs to outputs and can then make predictions on new, unseen data.

Unsupervised learning works with unlabeled data, finding hidden patterns or intrinsic structures within the data. Common techniques include clustering and dimensionality reduction. Reinforcement learning involves an agent learning to make decisions by interacting with an environment and receiving rewards or penalties.

Machine learning applications are widespread, including image recognition, natural language processing, recommendation systems, fraud detection, and autonomous vehicles. The field continues to evolve rapidly with advances in deep learning and neural networks.',
 'seeded',
 'ml_introduction.txt',
 'text/plain',
 '{"category": "education", "topic": "machine-learning", "difficulty": "beginner", "tags": ["ML", "AI", "basics"]}'::jsonb,
 true,
 'system');

-- Document 2: Natural Language Processing
INSERT INTO documents (id, title, content, source, file_name, file_type, metadata, is_active, created_by) VALUES
('22222222-2222-2222-2222-222222222222',
 'Natural Language Processing Fundamentals',
 'Natural Language Processing (NLP) is a branch of artificial intelligence that focuses on the interaction between computers and human language. It enables machines to read, understand, and derive meaning from human languages.

NLP combines computational linguistics with statistical machine learning and deep learning models. Key tasks in NLP include text classification, named entity recognition, sentiment analysis, machine translation, and question answering.

Text preprocessing is crucial in NLP and involves steps like tokenization (breaking text into words or sentences), stemming (reducing words to their root form), lemmatization (converting words to their base form), and removing stop words (common words like "the", "is", "at").

Modern NLP relies heavily on transformer architectures like BERT, GPT, and T5. These models use attention mechanisms to understand context and relationships between words. They are pre-trained on large text corpora and can be fine-tuned for specific tasks.

Applications of NLP include chatbots, virtual assistants, email filtering, sentiment analysis of social media, automatic summarization, and language translation services.',
 'seeded',
 'nlp_fundamentals.txt',
 'text/plain',
 '{"category": "education", "topic": "nlp", "difficulty": "intermediate", "tags": ["NLP", "text-processing", "transformers"]}'::jsonb,
 true,
 'system');

-- Document 3: Deep Learning Overview
INSERT INTO documents (id, title, content, source, file_name, file_type, metadata, is_active, created_by) VALUES
('33333333-3333-3333-3333-333333333333',
 'Deep Learning and Neural Networks',
 'Deep learning is a subset of machine learning that uses artificial neural networks with multiple layers (hence "deep") to progressively extract higher-level features from raw input. These networks are inspired by the structure and function of the human brain.

A neural network consists of interconnected nodes (neurons) organized in layers: an input layer, one or more hidden layers, and an output layer. Each connection has a weight that is adjusted during training. The network learns by adjusting these weights to minimize the difference between predicted and actual outputs.

Convolutional Neural Networks (CNNs) are specialized for processing grid-like data such as images. They use convolutional layers to automatically learn spatial hierarchies of features. CNNs have revolutionized computer vision tasks like image classification, object detection, and face recognition.

Recurrent Neural Networks (RNNs) and their variants (LSTM, GRU) are designed for sequential data like text and time series. They maintain a hidden state that captures information about previous inputs, making them suitable for tasks like language modeling and speech recognition.

Training deep neural networks requires large amounts of data and computational resources. Techniques like batch normalization, dropout, and data augmentation help prevent overfitting and improve generalization.',
 'seeded',
 'deep_learning_overview.txt',
 'text/plain',
 '{"category": "education", "topic": "deep-learning", "difficulty": "advanced", "tags": ["neural-networks", "CNN", "RNN"]}'::jsonb,
 true,
 'system');

-- Document 4: Data Science Principles
INSERT INTO documents (id, title, content, source, file_name, file_type, metadata, is_active, created_by) VALUES
('44444444-4444-4444-4444-444444444444',
 'Data Science Principles and Practices',
 'Data science is an interdisciplinary field that combines statistics, mathematics, programming, and domain expertise to extract insights and knowledge from data. It encompasses the entire data lifecycle from collection and cleaning to analysis and visualization.

The data science process typically follows these steps: problem definition, data collection, data cleaning and preparation, exploratory data analysis, feature engineering, model building, model evaluation, and deployment. Each step is crucial for building effective data-driven solutions.

Data cleaning often takes 60-80% of a data scientist''s time. It involves handling missing values, removing duplicates, dealing with outliers, and ensuring data quality. Poor quality data leads to poor model performance, following the principle of "garbage in, garbage out."

Exploratory Data Analysis (EDA) involves visualizing and summarizing data to understand patterns, relationships, and anomalies. Tools like histograms, scatter plots, box plots, and correlation matrices help reveal insights before building models.

Feature engineering is the process of creating new features from existing data to improve model performance. This requires domain knowledge and creativity. Good features can make the difference between a mediocre and excellent model.',
 'seeded',
 'data_science_principles.txt',
 'text/plain',
 '{"category": "education", "topic": "data-science", "difficulty": "intermediate", "tags": ["data-cleaning", "EDA", "feature-engineering"]}'::jsonb,
 true,
 'system');

-- Document 5: Python for AI
INSERT INTO documents (id, title, content, source, file_name, file_type, metadata, is_active, created_by) VALUES
('55555555-5555-5555-5555-555555555555',
 'Python Programming for Artificial Intelligence',
 'Python has become the de facto language for artificial intelligence and machine learning due to its simplicity, readability, and extensive ecosystem of libraries. Its syntax is clean and intuitive, making it accessible to beginners while powerful enough for experts.

Key Python libraries for AI include NumPy for numerical computing, Pandas for data manipulation, Matplotlib and Seaborn for visualization, Scikit-learn for traditional machine learning, TensorFlow and PyTorch for deep learning, and NLTK and spaCy for natural language processing.

NumPy provides efficient array operations and mathematical functions essential for working with numerical data. Pandas builds on NumPy to offer data structures like DataFrames for handling structured data, similar to spreadsheets or SQL tables.

Scikit-learn offers a consistent interface for various machine learning algorithms including classification, regression, clustering, and dimensionality reduction. It also provides tools for model evaluation, cross-validation, and hyperparameter tuning.

TensorFlow and PyTorch are the two most popular deep learning frameworks. TensorFlow, developed by Google, offers production-ready tools and deployment options. PyTorch, developed by Facebook, is known for its dynamic computation graphs and ease of debugging, making it popular in research.',
 'seeded',
 'python_for_ai.txt',
 'text/plain',
 '{"category": "education", "topic": "python", "difficulty": "beginner", "tags": ["Python", "libraries", "frameworks"]}'::jsonb,
 true,
 'system');

-- Add more sample documents count comment
COMMENT ON TABLE documents IS 'Stores documents in the knowledge base for RAG system. Seeded with 5 educational documents on AI/ML topics.';

