# Document Comparison Application

A comprehensive document comparison tool built with Angular frontend, Spring Boot backend, and advanced AI-powered text analysis using Sentence Transformers and LLM technology.

## Features

- **Multiple Comparison Types**:
  - Basic line-by-line comparison
  - Word-level comparison
  - Sentence-level comparison with AI
  - Paragraph-level comparison
  - Semantic comparison using LLM

- **Advanced AI Integration**:
  - Sentence Transformers for semantic similarity
  - LLM-powered text analysis
  - Confidence scoring for differences

- **User-Friendly Interface**:
  - Drag & drop file upload
  - Color-coded difference visualization
  - Similarity scoring and analysis
  - Comparison history management

- **File Support**:
  - Microsoft Word documents (.doc, .docx)
  - File size limit: 10MB

## Architecture

### Backend (Spring Boot)
- **Technology**: Java 17, Spring Boot 3.2, Maven
- **Database**: H2 (development), easily configurable for production databases
- **Document Processing**: Apache POI for Word document parsing
- **AI Integration**: Python integration for Sentence Transformers and LLM

### Frontend (Angular)
- **Technology**: Angular 17, TypeScript, Angular Material
- **Features**: Responsive design, drag & drop, real-time updates
- **Styling**: Material Design with custom themes

### AI/ML Components (Python)
- **Sentence Transformers**: all-MiniLM-L6-v2 model for semantic similarity
- **Flask Service**: REST API for Python integration
- **Libraries**: scikit-learn, numpy, transformers

## Project Structure

```
document-comparison-app/
├── backend/                          # Spring Boot application
│   ├── src/main/java/com/doccompare/
│   │   ├── controller/              # REST controllers
│   │   ├── service/                 # Business logic
│   │   ├── model/                   # JPA entities
│   │   ├── dto/                     # Data transfer objects
│   │   └── repository/              # Data access layer
│   ├── src/main/resources/          # Configuration files
│   ├── python-scripts/              # AI/ML integration
│   │   ├── document_comparison.py   # Core comparison logic
│   │   ├── flask_service.py         # Python REST service
│   │   └── requirements.txt         # Python dependencies
│   └── pom.xml                      # Maven configuration
├── frontend/                        # Angular application
│   └── document-comparison-frontend/
│       ├── src/app/
│       │   ├── components/          # Angular components
│       │   ├── services/            # Angular services
│       │   └── ...                  # Other Angular files
│       ├── package.json             # Node.js dependencies
│       └── angular.json             # Angular configuration
└── README.md                        # This file
```

## Getting Started

### Prerequisites

- **Java 17** or higher
- **Node.js 18** or higher
- **Python 3.8** or higher
- **Maven 3.6** or higher
- **Angular CLI** (optional, for development)

### Backend Setup

1. **Navigate to backend directory**:
   ```bash
   cd document-comparison-app/backend
   ```

2. **Install Python dependencies**:
   ```bash
   cd python-scripts
   pip install -r requirements.txt
   cd ..
   ```

3. **Start Python Flask service** (optional, for advanced AI features):
   ```bash
   cd python-scripts
   python flask_service.py
   ```
   The Python service will run on `http://localhost:5000`

4. **Run Spring Boot application**:
   ```bash
   mvn spring-boot:run
   ```
   The backend will run on `http://localhost:8080`

### Frontend Setup

1. **Navigate to frontend directory**:
   ```bash
   cd document-comparison-app/frontend/document-comparison-frontend
   ```

2. **Install dependencies**:
   ```bash
   npm install
   ```

3. **Start development server**:
   ```bash
   npm start
   # or
   ng serve
   ```
   The frontend will run on `http://localhost:4200`

## Usage

1. **Access the application** at `http://localhost:4200`

2. **Upload documents**:
   - Click or drag & drop source document
   - Click or drag & drop target document
   - Supported formats: .doc, .docx (max 10MB)

3. **Select comparison type**:
   - **Basic**: Simple line-by-line comparison
   - **Word**: Word-level analysis
   - **Sentence**: AI-powered sentence comparison
   - **Paragraph**: Paragraph-level comparison
   - **Semantic**: Advanced LLM-based semantic analysis

4. **View results**:
   - Similarity score and analysis
   - Color-coded text differences:
     - **Black**: Same text
     - **Green**: Added text
     - **Red with strikethrough**: Deleted text
     - **Orange**: Modified text

5. **Manage history**:
   - View previous comparisons
   - Download results
   - Access detailed analysis

## API Endpoints

### Document Comparison
- `POST /api/documents/compare` - Compare two documents
- `GET /api/documents/comparison-types` - Get available comparison types
- `GET /api/documents/health` - Health check

### History Management
- `GET /api/documents/history` - Get comparison history
- `GET /api/documents/history/{id}` - Get specific comparison

### Utility
- `POST /api/documents/upload-test` - Test file upload
- `GET /api/documents/supported-formats` - Get supported file formats

## Configuration

### Backend Configuration (`application.properties`)
```properties
# Server
server.port=8080

# Database (H2 for development)
spring.datasource.url=jdbc:h2:mem:doccompare
spring.h2.console.enabled=true

# File Upload
spring.servlet.multipart.max-file-size=10MB

# Python Service
python.service.url=http://localhost:5000
```

### Frontend Configuration
- API endpoint: `http://localhost:8080/api/documents`
- CORS enabled for development
- Material Design theme: Indigo-Pink

## Development

### Adding New Comparison Types

1. **Backend**: Extend `DocumentComparisonService`
2. **Python**: Add new comparison logic in `document_comparison.py`
3. **Frontend**: Update comparison type options

### Customizing UI
- Modify Angular Material theme in `styles.css`
- Update component templates and styles
- Add new components in `src/app/components/`

## Deployment

### Production Deployment

1. **Backend**:
   - Configure production database
   - Update `application-prod.properties`
   - Build: `mvn clean package`
   - Deploy JAR file

2. **Frontend**:
   - Build: `ng build --prod`
   - Deploy `dist/` folder to web server

3. **Python Service**:
   - Deploy Flask service with production WSGI server
   - Configure environment variables

## Troubleshooting

### Common Issues

1. **Python service not available**:
   - Check if Python dependencies are installed
   - Verify Flask service is running on port 5000
   - Application will fallback to basic comparison

2. **File upload fails**:
   - Check file format (.doc, .docx only)
   - Verify file size (max 10MB)
   - Check backend logs for errors

3. **CORS errors**:
   - Verify frontend URL in backend CORS configuration
   - Check if both services are running

## Contributing

1. Fork the repository
2. Create feature branch
3. Make changes
4. Add tests
5. Submit pull request

## License

This project is licensed under the MIT License.

## Support

For issues and questions:
- Check the troubleshooting section
- Review application logs
- Create an issue in the repository
