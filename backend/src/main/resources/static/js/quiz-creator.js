// Quiz Creator JavaScript

let questionCount = 0;

function addQuestion() {
    questionCount++;
    const questionHtml = `
        <div class="card mb-3" id="question-${questionCount}">
            <div class="card-header d-flex justify-content-between align-items-center">
                <h6 class="mb-0">Question ${questionCount}</h6>
                <button type="button" class="btn btn-sm btn-outline-danger" onclick="removeQuestion(${questionCount})">
                    <i class="bi bi-trash"></i> Supprimer
                </button>
            </div>
            <div class="card-body">
                <div class="mb-3">
                    <label class="form-label">Texte de la Question</label>
                    <textarea class="form-control" name="questionText" rows="2" required></textarea>
                </div>
                
                <div class="row">
                    <div class="col-md-6">
                        <label class="form-label">Type</label>
                        <select class="form-select" name="questionType" onchange="updateAnswerOptions(${questionCount})">
                            <option value="MULTIPLE_CHOICE">Choix Multiples</option>
                            <option value="TRUE_FALSE">Vrai/Faux</option>
                            <option value="SHORT_ANSWER">Réponse Courte</option>
                        </select>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label">Points</label>
                        <input type="number" class="form-control" name="points" value="1" min="1">
                    </div>
                </div>
                
                <div class="mt-3" id="answers-${questionCount}">
                    <label class="form-label">Réponses</label>
                    <div id="answers-container-${questionCount}">
                        <div class="input-group mb-2">
                            <div class="input-group-text">
                                <input type="radio" name="correct-${questionCount}" value="0">
                            </div>
                            <input type="text" class="form-control" name="answer" placeholder="Option 1">
                            <button type="button" class="btn btn-outline-secondary" onclick="addAnswer(${questionCount})">
                                <i class="bi bi-plus"></i>
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    `;
    
    document.getElementById('questionsContainer').insertAdjacentHTML('beforeend', questionHtml);
}

function removeQuestion(id) {
    const element = document.getElementById(`question-${id}`);
    if (element) {
        element.remove();
    }
}

function addAnswer(questionId) {
    const container = document.getElementById(`answers-container-${questionId}`);
    const answerCount = container.children.length;
    
    const answerHtml = `
        <div class="input-group mb-2">
            <div class="input-group-text">
                <input type="radio" name="correct-${questionId}" value="${answerCount}">
            </div>
            <input type="text" class="form-control" name="answer" placeholder="Option ${answerCount + 1}">
            <button type="button" class="btn btn-outline-danger" onclick="this.parentElement.remove()">
                <i class="bi bi-trash"></i>
            </button>
        </div>
    `;
    
    container.insertAdjacentHTML('beforeend', answerHtml);
}

function updateAnswerOptions(questionId) {
    const questionType = document.querySelector(`#question-${questionId} select[name="questionType"]`).value;
    const answersContainer = document.getElementById(`answers-${questionId}`);
    
    if (questionType === 'TRUE_FALSE') {
        answersContainer.innerHTML = `
            <label class="form-label">Réponse Correcte</label>
            <div class="btn-group" role="group">
                <input type="radio" class="btn-check" name="tf-answer-${questionId}" id="true-${questionId}" value="true">
                <label class="btn btn-outline-primary" for="true-${questionId}">Vrai</label>
                
                <input type="radio" class="btn-check" name="tf-answer-${questionId}" id="false-${questionId}" value="false">
                <label class="btn btn-outline-primary" for="false-${questionId}">Faux</label>
            </div>
        `;
    } else if (questionType === 'SHORT_ANSWER') {
        answersContainer.innerHTML = `
            <label class="form-label">Réponse Attendue</label>
            <textarea class="form-control" name="shortAnswer" rows="2" placeholder="Réponse correcte..."></textarea>
        `;
    } else {
        answersContainer.innerHTML = `
            <label class="form-label">Réponses</label>
            <div id="answers-container-${questionId}">
                <div class="input-group mb-2">
                    <div class="input-group-text">
                        <input type="radio" name="correct-${questionId}" value="0">
                    </div>
                    <input type="text" class="form-control" name="answer" placeholder="Option 1">
                    <button type="button" class="btn btn-outline-secondary" onclick="addAnswer(${questionId})">
                        <i class="bi bi-plus"></i>
                    </button>
                </div>
            </div>
        `;
    }
}

function generateQuestions() {
    const topic = document.getElementById('topic').value;
    const difficulty = document.getElementById('difficulty').value;
    const count = document.getElementById('questionCount').value;
    const type = document.getElementById('questionType').value;
    
    if (!topic) {
        alert('Veuillez spécifier un sujet');
        return;
    }
    
    // TODO: Call AI service to generate questions
    console.log(`Generating ${count} ${type} questions about ${topic} (${difficulty})`);
    
    // Simulate AI generation
    for (let i = 0; i < count; i++) {
        addQuestion();
    }
    
    alert('Questions générées avec succès! Veuillez les vérifier et les modifier si nécessaire.');
}

function generateWithAI() {
    document.getElementById('topic').focus();
    alert('Utilisez le panneau de génération IA à droite pour créer des questions automatiquement.');
}

function saveDraft() {
    // TODO: Implement draft saving
    alert('Brouillon enregistré (fonctionnalité à implémenter)');
}

// Initialize form
document.getElementById('quizForm').addEventListener('submit', function(e) {
    e.preventDefault();
    
    // TODO: Implement quiz creation
    alert('Quiz créé avec succès! (fonctionnalité à implémenter)');
});

// Add initial question
addQuestion();
