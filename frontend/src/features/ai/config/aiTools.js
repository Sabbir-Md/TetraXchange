
export const marketplaceCategories = [
  'Electronics',
  'Fashion',
  'Home & Living',
  'Books & Education',
  'Sports & Outdoors',
  'Accessories',
  'Other'
]

const field = (
  key,
  label,
  type = 'text',
  required = false,
  placeholder = ''
) => ({
  key,
  label,
  type,
  required,
  placeholder
})

const productFields = [
  field('title', 'Product name', 'text', true,
    'e.g. Lenovo ThinkPad T480'),

  field('description', 'Product details', 'textarea', false,
    'Brand, specifications, accessories and known defects'),

  field('condition', 'Product condition', 'condition'),

  field('category', 'Current category', 'category')
]

export const aiTools = {

  listing: [
    {
      id: 'generateTitle',
      title: 'Generate Product Title',
      description: 'Create a clear and attractive marketplace title.',
      fields: productFields
    },
    {
      id: 'generateDescription',
      title: 'Generate Description',
      description: 'Turn product details into a professional listing.',
      fields: productFields
    },
    {
      id: 'generateTags',
      title: 'Generate Search Tags',
      description: 'Discover relevant keywords for your product.',
      fields: productFields
    },
    {
      id: 'suggestCategory',
      title: 'Suggest Category',
      description: 'Find the best matching marketplace category.',
      fields: productFields,
      fixedPayload: {
        items: marketplaceCategories
      }
    },
    {
      id: 'suggestPrice',
      title: 'Suggest Price',
      description: 'Evaluate your asking price using comparable listings.',
      fields: [
        ...productFields,
        field('price', 'Your asking price (¥)', 'number'),
        field(
          'comparablePrices',
          'Comparable prices (¥)',
          'prices',
          false,
          'e.g. 500, 650, 700, 800'
        )
      ]
    }
  ],

  discovery: [
    {
      id: 'smartSearch',
      title: 'Smart Search',
      description: 'Convert natural language into marketplace search filters.',
      fields: [
        field(
          'text',
          'What are you looking for?',
          'textarea',
          true,
          'Find a laptop under 2000 yuan'
        )
      ]
    },
    {
      id: 'compareProducts',
      title: 'Compare Products',
      description: 'Compare specifications, prices and suitability.',
      minItems: 2,
      fields: [
        field(
          'items',
          'Products to compare',
          'items',
          true,
          'Enter one product with its details per line'
        ),
        field(
          'context',
          'Your requirements',
          'textarea',
          false,
          'Budget, preferred specifications and intended use'
        )
      ]
    },
    {
      id: 'recommendProducts',
      title: 'Product Recommendations',
      description: 'Find suitable products from supplied candidates.',
      minItems: 1,
      fields: [
        field(
          'items',
          'Available products',
          'items',
          true,
          'Enter one product with its details per line'
        ),
        field(
          'text',
          'Your requirements',
          'textarea',
          true,
          'Describe your budget and preferences'
        )
      ]
    }
  ],

  image: [
    {
      id: 'analyzeImage',
      title: 'Analyze Product Image',
      description: 'Identify visible product details and generate listing suggestions.',
      fields: [
        field('image', 'Product image', 'image', true)
      ]
    }
  ],

  communication: [
    {
      id: 'translate',
      title: 'Translate Text',
      description: 'Communicate with buyers and sellers in different languages.',
      fields: [
        field('text', 'Text to translate', 'textarea', true),
        field('targetLanguage', 'Target language', 'language', true)
      ]
    },
    {
      id: 'smartReply',
      title: 'Generate Smart Reply',
      description: 'Create friendly, professional and firm reply suggestions.',
      fields: [
        field('text', 'Incoming message', 'textarea', true),
        field('title', 'Product name'),
        field('price', 'Listed price (¥)', 'number')
      ]
    }
  ],

  trade: [
    {
      id: 'matchTrade',
      title: 'Match Trade',
      description: 'Evaluate possible product exchange opportunities.',
      minItems: 1,
      fields: [
        field('title', 'Your product', 'text', true),
        field('description', 'Your product details', 'textarea'),
        field('condition', 'Product condition', 'condition'),
        field('price', 'Estimated value (¥)', 'number'),
        field(
          'items',
          'Available trade candidates',
          'items',
          true,
          'Enter one trade candidate per line'
        ),
        field('context', 'Exchange preferences', 'textarea')
      ]
    },
    {
      id: 'summarizeReviews',
      title: 'Summarize Reviews',
      description: 'Understand customer feedback and recurring concerns.',
      minItems: 1,
      fields: [
        field('title', 'Product name'),
        field(
          'items',
          'Customer reviews',
          'items',
          true,
          'Enter one review per line'
        )
      ]
    }
  ],

  safety: [
    {
      id: 'detectScam',
      title: 'Scam Detection',
      description: 'Identify potential marketplace scam warning signs.',
      fields: [
        field(
          'text',
          'Suspicious message or listing',
          'textarea',
          true
        ),
        field('context', 'Additional context', 'textarea')
      ]
    },
    {
      id: 'moderateContent',
      title: 'Content Moderation',
      description: 'Assess potentially inappropriate marketplace content.',
      fields: [
        field('text', 'Content to assess', 'textarea', true),
        field('context', 'Additional context', 'textarea')
      ]
    }
  ]

}